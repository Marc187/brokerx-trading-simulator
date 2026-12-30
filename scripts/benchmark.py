"""Repeat the same local k6 experiment in each dedicated Docker project."""
import argparse
import contextlib
import csv
import subprocess
from pathlib import Path
from types import SimpleNamespace

from settlement import run


def benchmark(mode, output):
    project = "brokerx-bench-" + mode
    compose = ["docker", "compose", "-p", project, "-f", "docker-compose.yml"]
    if mode == "events":
        compose.extend(["-f", "compose.events.yml"])
    for service in ("wallet-service", "order-service", "matching-service"):
        value = subprocess.check_output(compose + [
            "exec", "-T", service, "sh", "-c", 'echo "${BROKERX_EVENTS_ENABLED:-false}"'
        ], text=True).strip()
        if value != ("true" if mode == "events" else "false"):
            raise SystemExit(f"Unexpected mode for {service}")

    with output.open("x", newline="", encoding="utf8") as stream:
        writer = None
        for index, vus in enumerate([2, 1, 2, 4, 4, 2, 1]):
            args = SimpleNamespace(project=project, count=20, notifications=True,
                                   outage=False, load=True, vus=vus)
            with contextlib.redirect_stdout(None):
                metrics = run(args)
            if (metrics["pairs"] != 20 or metrics["checks"] != 60
                    or metrics["failed_checks"] or metrics["error_rate"]):
                raise SystemExit("Incomplete or failed run")
            row = dict(mode=mode, run=index, warmup=int(index == 0), vus=vus)
            row.update({k: round(v, 3) for k, v in metrics.items()})
            if writer is None:
                writer = csv.DictWriter(stream, fieldnames=list(row), lineterminator="\n")
                writer.writeheader()
            writer.writerow(row)
            stream.flush()
            print(index, vus, row["pairs_s"], row["fill_p95_ms"], flush=True)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("mode", choices=["http", "events"])
    parser.add_argument("output", type=Path, help="New CSV path")
    options = parser.parse_args()
    benchmark(options.mode, options.output)
