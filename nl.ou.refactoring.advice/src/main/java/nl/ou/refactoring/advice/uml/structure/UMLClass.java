package nl.ou.refactoring.advice.uml.structure;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCode;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeClass;

/**
 * A Unified Modelling Language (UML) class.
 * 
 * @param diagram    The UML Class Diagram that owns this UML class. Cannot be
 *                   null.
 * @param classNode  The class node from the Refactoring Advice Graph (RAG).
 *                   Cannot be null.
 * @param name       The name of the UML class. Cannot be null, an empty string,
 *                   or a string that contains only white spaces.
 * @param attributes The UML class attributes. If null, defaults to an empty
 *                   list.
 * @param operations The UML class operations. If null, defaults to an empty
 *                   list.
 */
public final record UMLClass(UMLClassDiagram diagram, GraphNodeClass classNode, String name,
		Collection<UMLAttribute> attributes, Collection<UMLOperation> operations) implements UMLClassDiagramElement {
	public UMLClass {
		ArgumentGuard.requireNotNull(diagram, "diagram");
		ArgumentGuard.requireNotNull(classNode, "classNode");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(name, "name");
		if (attributes == null) {
			attributes = Collections.unmodifiableList(List.of());
		} else if (attributes instanceof List<UMLAttribute>) {
			attributes = Collections.unmodifiableList((List<UMLAttribute>) attributes);
		} else {
			attributes = attributes.stream().collect(Collectors.toUnmodifiableList());
		}
		if (operations == null) {
			operations = Collections.unmodifiableList(List.of());
		} else if (operations instanceof List<UMLOperation>) {
			operations = Collections.unmodifiableList((List<UMLOperation>) operations);
		} else {
			operations = operations.stream().collect(Collectors.toUnmodifiableList());
		}
	}

	@Override
	public GraphNodeCode getCodeNode() {
		return this.classNode();
	}

	@Override
	public UMLClassDiagram getDiagram() {
		return this.diagram();
	}
	
	@Override
	public final String toString() {
		return this.classNode.getClassName();
	}
}
