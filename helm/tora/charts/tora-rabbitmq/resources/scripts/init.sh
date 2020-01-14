#!/bin/bash

# fail script on error exit status + verbose script execution
set -ex

# wait for RabbitMQ to start
until rabbitmqctl node_health_check; do sleep 5; done
# run post-initialization commands
rabbitmqctl set_policy HA '^(?!amq\.|common.leaderelect).*' '{"ha-mode": "all", "ha-sync-mode": "automatic", "ha-promote-on-shutdown": "always"}'

# signal kubernetes that the container is ready
touch /tmp/ready
