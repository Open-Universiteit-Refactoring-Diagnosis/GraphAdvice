package nl.ou.refactoring.advice.uml.structure;

import nl.ou.refactoring.advice.contracts.ArgumentGuard;

/**
 * A note in a Unified Modelling Language (UML) Class Diagram.
 * 
 * @param diagram  The Unified Modelling Language (UML) Class Diagram that owns
 *                 this note. Cannot be null.
 * @param text     The text in the note. Cannot be null, empty string or a
 *                 string that contains only white spaces.
 * @param elements The {@link UMLClassDiagramElement} element(s) to which the
 *                 note refers. Cannot be null or an empty array.
 */
public final record UMLNote(UMLClassDiagram diagram, String text, UMLClassDiagramElement<?>... elements) {
	public UMLNote {
		ArgumentGuard.requireNotNull(diagram, "diagram");
		ArgumentGuard.requireNotNullEmptyOrWhiteSpace(text, "text");
		ArgumentGuard.requireNotNullOrEmpty(elements, "elements");
	}
}
