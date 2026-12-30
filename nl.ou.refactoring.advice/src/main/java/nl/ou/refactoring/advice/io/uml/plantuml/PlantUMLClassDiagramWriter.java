package nl.ou.refactoring.advice.io.uml.plantuml;

import java.io.StringWriter;
import java.util.Stack;
import java.util.stream.Collectors;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import nl.ou.refactoring.advice.SortOrder;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.io.uml.UMLClassDiagramWriter;
import nl.ou.refactoring.advice.io.uml.UMLClassDiagramWriterException;
import nl.ou.refactoring.advice.io.uml.UMLPackagePath;
import nl.ou.refactoring.advice.uml.structure.UMLClass;
import nl.ou.refactoring.advice.uml.structure.UMLClassDiagram;
import nl.ou.refactoring.advice.uml.structure.UMLPackage;
import nl.ou.refactoring.advice.uml.structure.UMLVisibility;

/**
 * Writes Unified Modelling Language (UML) Class Diagrams.
 */
public final class PlantUMLClassDiagramWriter extends PlantUMLWriter implements UMLClassDiagramWriter {
	private static final Logger LOGGER = LogManager.getLogger(PlantUMLClassDiagramWriter.class);

	private static String getSanitizedName(final String name) {
		return name.replace('*', '_');
	}

	private static void pushPackageChildren(
			final UMLPackage umlPackage,
			final Stack<UMLPackagePath> umlPackagePathStack,
			final String umlPackagePathCurrent) {
		for (final var umlPackageChild : umlPackage.getPackages()) {
			final var umlPackageChildPath = umlPackagePathCurrent + "." + umlPackageChild.getName();
			umlPackagePathStack.push(new UMLPackagePath(umlPackageChild, umlPackageChildPath));
		}
	}

	/**
	 * Initialises a new instance of {@link PlantUMLClassDiagramWriter}.
	 */
	public PlantUMLClassDiagramWriter(final StringWriter stringWriter) throws ArgumentNullException {
		super(stringWriter);
	}

	@Override
	public void write(final UMLClassDiagram umlClassDiagram)
			throws ArgumentNullException, UMLClassDiagramWriterException {
		ArgumentGuard.requireNotNull(umlClassDiagram, "diagram");
		LOGGER.debug("Writing UML Class Diagram to PlantUML format.");

		// @startuml [diagram name]
		this.writeStartUml(umlClassDiagram.getDiagramName());
		/*
		 * set separator none: merge packages, don't separate them. See
		 * "Automatic package creation" at https://plantuml.com/class-diagram
		 */
		this.writeSetSeparator("none");

		/*
		 * Iterate through the top level packages in the Class Diagram. Recursively
		 * write the relevant details of the abstract syntax tree.
		 */
		this.writeDomainModel(umlClassDiagram);

		/*
		 * Add notes that explain changes, dangers and resolutions.
		 */
		this.writeNotes(umlClassDiagram);

		// @enduml
		this.writeEndUml();
	}

	private void writeClass(final UMLClass umlClass) {
		// Class
		this.printLine(String.format("class %s {", getSanitizedName(umlClass.getName())));
		this.indentIncrease();

		this.writeClassAttributes(umlClass);
		this.writeClassOperations(umlClass);

		this.indentDecrease();
		this.printLine("}");

		// Inner Classes
		umlClass.getCompositions().forEach((composition) -> {
			final var innerClass = composition.component();
			this.writeClass(innerClass);
			this.printLine(
					String.format(
							"%s +-- %s",
							getSanitizedName(umlClass.getName()),
							getSanitizedName(innerClass.getName())));
		});

		// Specialisations
		umlClass.getGeneralisation().ifPresent((generalisation) -> {
			final var generalisationClass = generalisation.parent();
			this.printLine(
					String.format(
							"%s <|-- %s",
							getSanitizedName(generalisationClass.getName()),
							getSanitizedName(umlClass.getName())));
		});
	}

	private void writeClassAttributes(final UMLClass umlClass) {
		final var umlAttributes = umlClass.getAttributes(SortOrder.ASCENDING);
		for (final var umlAttribute : umlAttributes) {
			final var stringBuilder = new StringBuilder();

			// Visibility
			final var umlAttributeVisibility = umlAttribute.getVisibility();
			stringBuilder.append(switch (umlAttributeVisibility) {
				case UMLVisibility.PRIVATE -> "-";
				case UMLVisibility.PACKAGE -> "~";
				case UMLVisibility.PROTECTED -> "#";
				case UMLVisibility.PUBLIC -> "+";
				default -> "";
			});

			// Name
			stringBuilder.append(getSanitizedName(umlAttribute.getName()));

			// Type
			final var umlAttributeTypeName = umlAttribute.getTypeName();
			if (umlAttributeTypeName != null && umlAttributeTypeName != "") {
				stringBuilder.append(" : " + umlAttributeTypeName);
			}
			this.printLine(stringBuilder.toString());
		}
	}

	private void writeClassOperations(final UMLClass umlClass) {
		final var umlOperations = umlClass.getOperations(SortOrder.ASCENDING);
		for (final var umlOperation : umlOperations) {
			final var stringBuilder = new StringBuilder();

			// Visibility
			final var umlOperationVisibility = umlOperation.getVisibility();
			stringBuilder.append(switch (umlOperationVisibility) {
				case UMLVisibility.PRIVATE -> "-";
				case UMLVisibility.PACKAGE -> "~";
				case UMLVisibility.PROTECTED -> "#";
				case UMLVisibility.PUBLIC -> "+";
				default -> "";
			});

			// Signature
			final var umlOperationReturnTypeName = umlOperation.getOperationReturnTypeName();
			if (umlOperationReturnTypeName != null && umlOperationReturnTypeName != "") {
				stringBuilder.append(umlOperationReturnTypeName + " ");
			}
			stringBuilder.append(umlOperation.getName() + "(");
			final var umlOperationParameters = umlOperation.getOperationParameters();
			stringBuilder.append(String.join(", ", umlOperationParameters.stream().map(umlOperationParameter -> {
				final var umlOperationParameterName = umlOperationParameter.name();
				final var umlOperationParameterTypeName = umlOperationParameter.typeName();
				return umlOperationParameterTypeName == null
						? umlOperationParameterName
						: String.format("%s : %s", umlOperationParameterName, umlOperationParameterTypeName);
			}).collect(Collectors.toUnmodifiableList())));
			stringBuilder.append(")");

			this.printLine(stringBuilder.toString());
		}
	}

	private void writeDomainModel(final UMLClassDiagram umlClassDiagram) {
		final var topLevelPackages =
				umlClassDiagram.getPackages()
						.stream()
						.filter((umlPackage) -> umlPackage.getCodeNode().getParent().isEmpty())
						.collect(Collectors.toUnmodifiableSet());
		for (final var umlPackage : topLevelPackages) {
			this.writePackage(umlPackage);
		}
	}

	private void writeNotes(final UMLClassDiagram umlClassDiagram) {
		var noteCounter = 0;
		for (final var umlNote : umlClassDiagram.getNotes()) {
			this.printLine(String.format("note \"%s\" as N%d", umlNote.text(), noteCounter));
			for (final var umlNoteElement : umlNote.elements()) {
				this.printLine(String.format("N%d .. %s", noteCounter, getSanitizedName(umlNoteElement.getNameFull())));
			}
		}
		LOGGER.trace("Wrote {} notes", noteCounter);
	}

	private void writePackage(final UMLPackage umlPackage) {
		final var umlPackagePathStack = new Stack<UMLPackagePath>();
		// root node
		umlPackagePathStack.push(new UMLPackagePath(umlPackage, umlPackage.getName()));

		while (!umlPackagePathStack.isEmpty()) {
			final var umlPackagePathCurrent = umlPackagePathStack.pop();
			final var umlPackageCurrent = umlPackagePathCurrent.umlPackage();
			final var umlPackageCurrentPathString = umlPackagePathCurrent.path();

			final var umlClasses = umlPackageCurrent.getClasses(SortOrder.ASCENDING);
			final var hasContents = !umlClasses.isEmpty();

			if (hasContents) {
				this.printLine(String.format("namespace %s {", umlPackageCurrentPathString));
				this.indentIncrease();

				LOGGER.trace(
						"Found {} classes in package {}, writing classes",
						umlClasses.size(),
						umlPackageCurrentPathString);
				for (final var umlClass : umlClasses) {
					this.writeClass(umlClass);
				}

				pushPackageChildren(umlPackageCurrent, umlPackagePathStack, umlPackageCurrentPathString);

				this.indentDecrease();
				this.printLine("}");
			} else {
				LOGGER.trace("No classes found in package {}", umlPackageCurrentPathString);
				pushPackageChildren(umlPackageCurrent, umlPackagePathStack, umlPackageCurrentPathString);
			}
		}
	}
}