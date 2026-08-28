#!/bin/sh
set -e

# Bind-mounting the repo means git commands run as root against a
# host-owned working tree; git refuses that ("dubious ownership") on
# Linux hosts, which breaks the git-changelist-maven-extension.
git config --global --add safe.directory /workspace

exec "$@"
