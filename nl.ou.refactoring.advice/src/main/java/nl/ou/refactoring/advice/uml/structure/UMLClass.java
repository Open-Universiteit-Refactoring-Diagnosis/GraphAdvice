package nl.ou.refactoring.advice.uml.structure;

import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * A Unified Modelling Language (UML) class.
 * 
 * @param diagram    The UML Class Diagram that owns this UML class.
 * @param name       The name of the UML class.
 * @param attributes The UML class attributes.
 * @param operations The UML class operations.
 */
public final record UMLClass(UMLClassDiagram diagram, String name, Collection<UMLAttribute> attributes,
		Collection<UMLOperation> operations) implements UMLClassDiagramElement {
	public UMLClass {
		ArgumentGuard.requireNotNull(diagram, "diagram");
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
}
