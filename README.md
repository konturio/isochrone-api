# isochrone-api

API to serve and calculate isochrones

To start Jetty Server run app without any options. After server is run it restarts processing for uncalculated isochrones.

As `-h` option is not working for this app due to MyBatis integration here is list of available options and env variables:

#####OPTIONS
      --calculation-restart
           Restarts isochrone calculation.

      --catalog=catalog_name
           Catalog against which 'liquibase dropAll' will be executed.

      --config=yaml_location
           Specifies YAML config location, which can be a file path or a URL.

      --lb-changelog-sync
           Mark all changes as executed in the database.

      --lb-changelog-sync-sql
           Writes SQL to mark all changes as executed in the database to STDOUT.

      --lb-clear-check-sums
           Clears all checksums in the current changelog, so they will be
           recalculated next update.

      -x [val], --lb-context[=val]
           Specifies Liquibase context to control which changeSets will be
           executed in migration run.

      -d [val], --lb-default-schema[=val]
           Specifies the default schema to use for managed database objects and
           for Liquibase control tables.

      --lb-drop-all
           Drops all database objects in the configured schema(s). Note that
           functions, procedures and packages are not dropped.

      -u, --lb-update
           Updates DB with available migrations

      -v, --lb-validate
           Checks the changelog for errors.

      -s schema_name, --schema=schema_name
           Schema against which 'liquibase dropAll' will be executed.

#####ENVIRONMENT
      DB_MAX_POOL_SIZE

      DB_PASSWORD

      DB_URL

      DB_USER


Process finished with exit code 0
