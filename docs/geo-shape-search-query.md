# Geo-Shape Search Example for `siteGeom`

## Overview

This document demonstrates how to perform a **geo-shape search** on **sites** using the `siteGeom` field on the site index (`dina_site_index`).

Collecting events only keep the reference to their site: search-cli requests sites with an empty sparse fieldset
(`fields[site]=`), so `dina_collecting_event_index` stores the site uuid (`data.relationships.site.data.id`) but none of its attributes.
Use the site ids matching the geo-shape query to find the collecting events.

---

## Example: Polygon Geo Search

The following query returns the sites where `siteGeom` **intersects with a polygon drawn by the user**.

`POST /search-ws/search?indexName=dina_site_index`

```json
{
  "query": {
    "geo_shape": {
      "data.attributes.siteGeom": {
        "shape": {
          "type": "polygon",
          "coordinates": [
            [
              [-73.60, 45.50],
              [-73.55, 45.50],
              [-73.55, 45.55],
              [-73.60, 45.55],
              [-73.60, 45.50]
            ]
          ]
        },
        "relation": "intersects"
      }
    }
  },
  "_source": {
    "includes": ["data.id", "data.attributes.name", "data.attributes.code"]
  }
}
```

The collecting events of those sites are then retrieved from `dina_collecting_event_index` using the `data.id` values
returned by the site search:

`POST /search-ws/search?indexName=dina_collecting_event_index`

```json
{
  "query": {
    "terms": {
      "data.relationships.site.data.id": ["<site-uuid-1>", "<site-uuid-2>"]
    }
  }
}
```

search-ws returns 20 hits by default. Use `size` and `from` in the request body to page through larger results.

## Explanation

| Field                             | Description                                               |
| --------------------------------- | --------------------------------------------------------- |
| `data.attributes.siteGeom`        | The geo_shape field representing the site geometry        |
| `shape`                           | GeoJSON geometry representing the shape drawn by the user |
| `type: polygon`                   | GeoJSON geometry type of the shape drawn in the UI        |
| `relation`                        | Spatial relation operator (default: `intersects`)         |
| `data.relationships.site.data.id` | Site uuid stored in each collecting event                 |

## Spatial Relation Options

The `relation` parameter defines how the query shape interacts with indexed shapes:

| Relation     | Description                                                |
| ------------ | ---------------------------------------------------------- |
| `intersects` | Returns shapes that intersect the query geometry (default) |
| `within`     | Returns shapes completely inside the query geometry       |
| `contains`   | Returns shapes that contain the query geometry            |
| `disjoint`   | Returns shapes that do not intersect the query geometry   |
