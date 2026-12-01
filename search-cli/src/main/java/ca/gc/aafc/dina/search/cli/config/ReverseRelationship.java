package ca.gc.aafc.dina.search.cli.config;

import java.util.Set;

/**
 * A reverse relationship represents a relationship where another resource is pointing to the resource.
 * @param type the type of the resource (requires to have a matching ApiResourceDescriptor)
 * @param relationshipName name of the relationship to send a GET request to retrieve the resource (if there is one)
 * @param includes optional relationships of the reverse resource to include in the request (e.g. materialSample).
 *                 The included resources are added to the document's included section.
 */
public record ReverseRelationship(String type, String relationshipName, Set<String> includes) {
}
