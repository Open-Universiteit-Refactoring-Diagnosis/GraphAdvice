package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * A Unified Modelling Language (UML) attribute.
 * 
 * @param name       The name of the UML attribute.
 * @param typeName   The name of the attribute's data type.
 * @param visibility The visibility of the UML attribute.
 */
public final record UMLAttribute(String name, String typeName, UMLVisibility visibility)
		implements UMLClassDiagramElement {
	public UMLAttribute {
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(name, "name");
		if (typeName == null) {
			typeName = "";
		}
		if (visibility == null) {
			visibility = UMLVisibility.PACKAGE; // Default in Java, at least.
		}
	}
}
