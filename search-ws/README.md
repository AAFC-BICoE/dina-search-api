# search-ws

AAFC DINA search-ws implementation.

The search-ws application provides a thin layer of abstraction on top of a DINA managed Elasticsearch cluster. Four search endpoints are currently supported: autocomplete, search, count, and mapping. The search, count, and autocomplete endpoints forward requests to the Elasticsearch cluster.


## Required

* Java 25
* Maven 3.8 (tested)
* Docker 19+ (for running integration tests)

## To Run
<br/>

### Dependencies
To be fully functional search-ws depends on the following services to be up and running:
* DINA Managed Elasticsearch cluster.


For testing purposes, a [Docker Compose](https://docs.docker.com/compose/) example file is available in the `local` folder.

Create a new docker-compose.yml file and .env file from the example file in the local directory:

```
cp local/docker-compose.yml.example docker-compose.yml
cp local/*.env .
```

Start the app:

```
docker compose up
```

Once the services have started you can access the search-ws REST API at port 8085 on the localhost.

## Endpoints

* search-ws/auto-complete
* search-ws/search
* search-ws/count
* search-ws/mapping

The application also exposes an API information endpoint under the configured `dina.apiPrefix`.

### Autocomplete

```
GET http://<target-server>:8085/search-ws/auto-complete?prefix=<string>&autoCompleteField=<fully qualified field>&additionalField=<fully qualified field>&indexName=<target index name>
```
Content-Type: `application/json`

- `prefix` = string that we are looking matches
- `autoCompleteField` = Fully qualified field that has been mapped as 'search_as_you_type'
- `indexName` = name of the Elasticsearch index (e.g. `dina_agent_index`)

Optional parameters:
- `additionalField` = Fully qualified field to add as an alternative to the autocomplete field
- `restrictedField` = Fully qualified field to filter on (e.g. `data.relationships.data.id`)
- `restrictedFieldValue` = value to filter on the field in `restrictedField`
- `group` = a group to filter on

### search
Generic searches based on an Elasticsearch-compatible JSON payload.
```
POST http://<target-server>:8085/search-ws/search?indexName=<target-index-name>
```
Content-Type: `application/json`

- `target-server` = localhost
- `indexName` = `dina_agent_index`

### count
Generic count based on an Elasticsearch-compatible JSON payload.
```
POST http://<target-server>:8085/search-ws/count?indexName=<target-index-name>
```
Content-Type: `application/json`

- `target-server` = localhost
- `indexName` = `dina_agent_index`

The query should be sent in the body of the POST.
 
## Mapping

```
GET http://<target-server>:8085/search-ws/mapping?indexName=<target-index-name>
```
Response: The structure contained in the body section of the payload is made up of three logical sections presented in the following extract:

```
{
    "indexName": "dina_material_sample_index",
    "attributes": [
        {
            "name": "verbatimDeterminer",
            "type": "text",
            "fields" : ["keyword"],
            "path": "data.attributes"
        },
        {
            "name": "publiclyReleasable",
            "type": "boolean",
            "path": "data.attributes"
        }
    ],
    "relationships": [
        {
            "name": "type",
            "value": "collecting-event",
            "path": "included",
            "attributes": [
                {
                    "name": "createdOn",
                    "type": "date",
                    "path": "attributes"
                },
                {
                    "name": "createdBy",
                    "type": "text",
                    "path": "attributes"
                }
            ]
        }
    ]
}
```

Relationship section is made of the objects listed as external relationship to the object.
The relationship object fields are as follows:

- `name` = Elasticsearch type of the attribute
- `value` = Name of the DINA relationship (collecting-event, organism...)
- `path` = Root path for the relationship.


Attributes section is made of the following fields

- `name` = name of the attribute
- `type` = Elasticsearch type of the attribute
- `fields` = Elasticsearch fields of the attribute if [multi-fields](https://www.elastic.co/guide/en/elasticsearch/reference/current/multi-fields.html) is used
- `path` = Relative path to get to the attribute value within a document. Fully qualified path is built from 
           the relationship path + attribute path + attribute name (path + path + name)
- `subtype` = More specific type on top of Elasticsearch type. Mostly used for dates to know if the time and timezone can be used for search. Possible values: `local_date`, `local_date_time`, `date_time` and `date_time_optional_tz`
  See [User Guide](https://aafc-bicoe.github.io/dina-documentation/#date-time) for definitions.

## Examples

### Autocomplete a value equal to 'Jim' by looking at displayname
```
http://localhost:8085/search-ws/auto-complete?prefix=Jim&autoCompleteField=data.attributes.displayName&indexName=dina_agent_index
```

### Autocomplete a value equal to 'Jim' by looking at displayname and aliases
```
http://localhost:8085/search-ws/auto-complete?prefix=Jim&autoCompleteField=data.attributes.displayName&additionalField=data.attributes.aliases&indexName=dina_agent_index
```

*Note:* The provided fields (autoCompleteField and additionalField) have to match the one defined in the selected index.

As described in the **Autocomplete** section, `additionalField` is optional. When provided, the search also uses that field.

### Sample auto-complete by using search endpoint

#### dina_agent_index displayname in data section

```
{
  "query": {
    "multi_match": {
      "query": "<string-to-auto-complete>",
      "type": "bool_prefix",
      "fields": [
        "data.attributes.displayName.autocomplete",
        "data.attributes.displayName.autocomplete._2gram",
        "data.attributes.displayName.autocomplete._3gram",
        "data.attributes.aliases"
      ] 
    }
  }
}
```
string-to-auto-complete = the string that the caller wants to find autocomplete matches

#### dina_agent_index displayName in included section

```
{
  "query": {
    "multi_match": {
      "query": "<string-to-auto-complete>",
      "type": "bool_prefix",
      "fields": [
        "included.attributes.displayName.autocomplete",
        "included.attributes.displayName.autocomplete._2gram",
        "included.attributes.displayName.autocomplete._3gram",
        "included.attributes.aliases"
      ] 
    }
  }
}

string-to-auto-complete = the string that the caller wants to find autocomplete matches

```


## Sample Queries

### Get all entries from a specific index

```
{
    "query": {
        "match_all": {}
    }
}
```


### Get entries matching specific conditions

```
{
  "query": {
    "bool": {
      "must": [
        { "match": { "included.type":  "person" }},
        { "match": { "included.attributes.email": "yves" }}
      ],
      "must_not": [
        { "match": { "included.attributes.email": "bob" }}
      ]
    }
  }
}
```

Cleanup:
```
docker compose down
```

## Testing
Run tests using `mvn -pl search-ws -am verify`. Docker is required so the integration tests can launch an Elasticsearch test container.

## IDE

`search-ws` requires [Project Lombok](https://projectlombok.org/) to be setup in your IDE.
