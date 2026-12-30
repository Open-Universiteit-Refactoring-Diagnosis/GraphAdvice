package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.nodes.code.GraphNodeCodeAccessModifier;
import nl.ou.refactoring.advice.nodes.code.classes.GraphNodeAttribute;

/**
 * A Unified Modelling Language (UML) attribute.
 */
public final class UMLAttribute extends UMLClassDiagramElement<GraphNodeAttribute> {
	private final UMLVisibility visibility;

	/**
	 * Initialises a new instance of a Unified Modelling Language (UML) attribute.
	 * 
	 * @param diagram       The Unified Modelling Language (UML) Class Diagram that
	 *                      owns this attribute. Cannot be null.
	 * @param attributeNode The attribute node from the Refactoring Advice Graph
	 *                      (RAG). Cannot be null.
	 * @throws ArgumentNullException Thrown if diagram or attributeNode is null.
	 */
	public UMLAttribute(final UMLClassDiagram diagram, final GraphNodeAttribute attributeNode)
			throws ArgumentNullException {
		super(diagram, attributeNode);
		this.visibility = switch (attributeNode.getAccessModifier()) {
			case GraphNodeCodeAccessModifier.PRIVATE -> UMLVisibility.PRIVATE;
			case GraphNodeCodeAccessModifier.PROTECTED -> UMLVisibility.PROTECTED;
			case GraphNodeCodeAccessModifier.PACKAGE -> UMLVisibility.PACKAGE;
			case GraphNodeCodeAccessModifier.PUBLIC -> UMLVisibility.PUBLIC;
			default -> UMLVisibility.PACKAGE; // default in Java.
		};
	}

	@Override
	public String getName() {
		return this.codeNode.getAttributeName();
	}

	@Override
	public String getNameFull() {
		final var stringBuilder = new StringBuilder();
		this.codeNode.getClassNode().ifPresent((classNode) -> {
			/*
			classNode.getPackageNode().ifPresent((packageNode) -> {
				stringBuilder.append(packageNode.getPackageNameFull() + ".");
			});
			*/
			stringBuilder.append(classNode.getClassName() + "::");
		});
		stringBuilder.append(this.codeNode.getAttributeName());
		return stringBuilder.toString();
	}

	/**
	 * Gets the name of the attribute's type.
	 * 
	 * @return The name of the attribute's type.
	 */
	public String getTypeName() {
		return this.codeNode.getType().map((typeNode) -> typeNode.getTypeName()).orElse("");
	}

	/**
	 * Gets the visibility of the attribute.
	 * 
	 * @return The visibility of the attribute.
	 */
	public UMLVisibility getVisibility() {
		return this.visibility;
	}

	@Override
	public String toString() {
		return this.codeNode.getAttributeName();
	}
}
