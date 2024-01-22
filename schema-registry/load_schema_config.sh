#!/bin/bash

schema_registry_url=$1
subject=$2
config_file=$3
echo "===> registering JSON config ${config_file} as ${subject}"
curl -X PUT -H "Content-Type: application/vnd.schemaregistry.v1+json" \
    --data @$config_file ${schema_registry_url}/config/${subject}
