#!/bin/sh
set -euC
cd "$(dirname "$0")/.."
umask 077
db_pass=$(openssl rand -hex 32)
jwt_secret=$(openssl rand -hex 32)
sed -e "s/^DB_PASS=.*/DB_PASS=$db_pass/" -e "s/^JWT_SECRET=.*/JWT_SECRET=$jwt_secret/" .env.example > .env
