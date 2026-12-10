package nl.ou.refactoring.advice.uml.structure;

import java.util.Collection;
import java.util.Collections;
import java.util.Set;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * A Unified Modelling Language (UML) package.
 * 
 * @param diagram  The UML Class Diagram that owns this UML package.
 * @param name     The name of the UML package.
 * @param packages The packages in the UML package.
 * @param classes  The classes in the UML package.
 */
public final record UMLPackage(UMLClassDiagram diagram, String name, Collection<UMLPackage> packages,
		Collection<UMLClass> classes) implements UMLClassDiagramElement {
	public UMLPackage {
		ArgumentGuard.requireNotNull(diagram, "diagram");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(name, "name");
		if (packages == null) {
			packages = Set.of();
		} else {
			packages = Collections.unmodifiableCollection(packages);
		}
		if (classes == null) {
			classes = Set.of();
		} else {
			classes = Collections.unmodifiableCollection(classes);
		}
	}
}
