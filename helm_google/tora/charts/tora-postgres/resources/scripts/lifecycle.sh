#!/bin/bash
while [[ $STATUS != 0 ]]; do
  pg_isready --host $POD_IP
  STATUS=$?
  sleep 1
done
psql --host $POD_IP --file /tmp/scripts/create_db.sql
psql --host $POD_IP --file /tmp/scripts/create_partitions.sql