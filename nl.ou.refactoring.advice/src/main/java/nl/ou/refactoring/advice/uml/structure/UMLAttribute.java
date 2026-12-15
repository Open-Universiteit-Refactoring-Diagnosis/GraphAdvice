package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeAttribute;

/**
 * A Unified Modelling Language (UML) attribute.
 * 
 * @param diagram       The Unified Modelling Language (UML) Class Diagram that
 *                      owns this attribute. Cannot be null.
 * @param attributeNode The attribute node from the Refactoring Advice Graph
 *                      (RAG). Cannot be null.
 * @param name          The name of the UML attribute. Cannot be null, an empty
 *                      string, or a string that contains only white spaces.
 * @param typeName      The name of the attribute's data type. If null, defaults
 *                      to an empty string.
 * @param visibility    The visibility of the UML attribute. If null, defaults
 *                      to {@link UMLVisibility.PACKAGE}.
 */
public final record UMLAttribute(UMLClassDiagram diagram, GraphNodeAttribute attributeNode, String name,
		String typeName, UMLVisibility visibility) implements UMLClassDiagramElement {
	public UMLAttribute {
		ArgumentGuard.requireNotNull(diagram, "diagram");
		ArgumentGuard.requireNotNull(attributeNode, "attributeNode");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(name, "name");
		if (typeName == null) {
			typeName = "";
		}
		if (visibility == null) {
			visibility = UMLVisibility.PACKAGE; // Default in Java, at least.
		}
	}

	@Override
	public GraphNodeCode getCodeNode() {
		return this.attributeNode();
	}

	@Override
	public UMLClassDiagram getDiagram() {
		return this.diagram();
	}
	
	@Override
	public final String toString() {
		return this.attributeNode.getAttributeName();
	}
}
