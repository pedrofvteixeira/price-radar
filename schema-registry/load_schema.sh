#!/bin/bash

schema_registry_url=$1
subject=$2
schema_file=$3
tmpfile=$(mktemp)
export SCHEMA=$(cat "$schema_file")
echo "===> registering JSON schema ${schema_file} as ${subject}"
echo '{"schema":"","schemaType":"JSON"}' | jq --arg schema "$SCHEMA" '.schema = $schema' \
   > $tmpfile
curl -X POST -H "Content-Type: application/vnd.schemaregistry.v1+json" \
    --data @$tmpfile ${schema_registry_url}/subjects/${subject}/versions
rm $tmpfile
