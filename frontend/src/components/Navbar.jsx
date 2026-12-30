import ExecutionNotice from "./ExecutionNotice";
import { Link, NavLink } from "react-router-dom";
import { useAuth } from "@/auth/useAuth";

export default function Navbar({ name }) {
  const { logout } = useAuth();
  return <nav className="bx-nav" aria-label="Main">
    <Link to="/portfolio" className="bx-logo">Broker<span>X</span></Link>
    <div className="bx-links">{["Portfolio", "Market", "Orders", "Wallet"].map(label =>
      <NavLink key={label} to={"/" + label.toLowerCase()}>{label}</NavLink>)}</div>
    <div className="bx-user"><span>{name}</span><button onClick={logout}>Sign out</button></div>
    <ExecutionNotice />
  </nav>;
}
