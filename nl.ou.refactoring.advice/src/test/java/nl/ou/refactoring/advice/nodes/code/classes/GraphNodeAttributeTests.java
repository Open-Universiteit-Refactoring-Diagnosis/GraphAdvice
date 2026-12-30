package nl.ou.refactoring.advice.nodes.code.classes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.nodes.code.tokens.GraphNodeIdentifier;
import nl.ou.refactoring.advice.nodes.mechanics.microsteps.GraphNodeMicrostepAddField;

final class GraphNodeAttributeTests {
	@Test
	@DisplayName("Should get the microstep that added the attribute")
	void getAddedByTest() {
		// Arrange
		final var graph = new Graph("Added By");
		final var attributeNodeAdded =
				new GraphNodeAttribute(graph, GraphNodeIdentifier.computeIdentifier(graph, "attributeName"));
		final var addFieldMicrostepNode = new GraphNodeMicrostepAddField(graph);
		addFieldMicrostepNode.adds(attributeNodeAdded);

		// Act
		final var addedByNodeOptional = attributeNodeAdded.getAddedBy();

		// Assert
		assertTrue(addedByNodeOptional.isPresent());
		final var addedByNode = addedByNodeOptional.get();
		assertEquals(addFieldMicrostepNode, addedByNode);
	}
}
