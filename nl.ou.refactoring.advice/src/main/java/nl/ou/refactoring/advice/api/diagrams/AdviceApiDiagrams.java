package nl.ou.refactoring.advice.api.diagrams;

import java.io.StringReader;
import java.io.StringWriter;

import javax.xml.parsers.DocumentBuilderFactory;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import nl.ou.refactoring.advice.Graph;
import nl.ou.refactoring.advice.api.AdviceApiWorkflowExportFailedException;
import nl.ou.refactoring.advice.contracts.ArgumentGuard;
import nl.ou.refactoring.advice.contracts.ArgumentNullException;
import nl.ou.refactoring.advice.io.plantuml.GraphPlantUmlSvgGenerator;
import nl.ou.refactoring.advice.io.uml.plantuml.PlantUMLClassDiagramWriter;
import nl.ou.refactoring.advice.uml.structure.UMLClassDiagram;

/**
 * Features for generating diagrams from a Refactoring Advice Graph (RAG).
 */
public final class AdviceApiDiagrams {
	/**
	 * Logs messages for debugging and troubleshooting.
	 */
	private static final Logger LOGGER = LogManager.getLogger(AdviceApiDiagrams.class);

	/**
	 * A singleton instance of {@link AdviceApiDiagrams}.
	 */
	public static final AdviceApiDiagrams INSTANCE = new AdviceApiDiagrams();

	/**
	 * Initialises a new instance of {@link AdviceApiDiagrams}. This is a singleton
	 * class, so only call this constructor for the singleton instance.
	 */
	private AdviceApiDiagrams() {
		// NOOP
	}

	/**
	 * Appends a UML Class Diagram from a Refactoring Advice Graph (RAG) to an HTML
	 * Element's children.
	 *
	 * @param graph        The Refactoring Advice Graph (RAG) from which to export a
	 *                     UML Class Diagram. Cannot be null.
	 * @param diagramType  The type of Unified Modelling Language (UML) class
	 *                     diagram to append. Cannot be null.
	 * @param ownerElement The owner HTML Element to which to append the UML Class
	 *                     Diagram. Cannot be null.
	 * @return The HTML Element that now contains the Scalable Vector Graphics (SVG)
	 *         element of the UML Class Diagram from the Refactoring Advice Graph
	 *         (RAG).
	 * @throws AdviceApiClassDiagramExportFailedException Thrown if the export of
	 *                                                    the Scalable Vector
	 *                                                    Graphics (SVG) of the UML
	 *                                                    Class Diagram from the
	 *                                                    Refactoring Advice Graph
	 *                                                    (RAG) failed.
	 * @throws ArgumentNullException                      Thrown if graph,
	 *                                                    diagramType or
	 *                                                    ownerElement is null.
	 */
	public static Element appendClassDiagramToHtml(
			final Graph graph,
			final UMLClassDiagram.DiagramType diagramType,
			final Element ownerElement) throws AdviceApiClassDiagramExportFailedException, ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNull(diagramType, "diagramType");
		ArgumentGuard.requireNotNull(ownerElement, "ownerElement");
		LOGGER.debug("Appending Class Diagram to HTML through the specified owner element");
		final var ownerDocument = ownerElement.getOwnerDocument();
		LOGGER.debug("Creating SVG elements for UML Class Diagram");
		final var classDiagramSvgDocument = exportClassDiagram(graph, diagramType);
		final var classDiagramSvgElement = classDiagramSvgDocument.getDocumentElement();
		LOGGER.debug("Appending SVG root element as a child of the specified owner element");
		ownerElement.appendChild(ownerDocument.importNode(classDiagramSvgElement, true));
		return ownerElement;
	}

	/**
	 * Exports a UML Class Diagram from a Refactoring Advice Graph (RAG).
	 *
	 * @param graph       The Refactoring Advice Graph (RAG) from which to export a
	 *                    Unified Modelling Language (UML) class diagram. Cannot be
	 *                    null.
	 * @param diagramType The type of Unified Modelling Language (UML) class diagram
	 *                    to export. Cannot be null.
	 * @return An XML document that contains Scalable Vector Graphics (SVG).
	 * @throws AdviceApiClassDiagramExportFailedException Thrown if the export
	 *                                                    failed.
	 * @throws ArgumentNullException                      Thrown if graph or
	 *                                                    diagramType is null.
	 */
	public static Document exportClassDiagram(final Graph graph, final UMLClassDiagram.DiagramType diagramType)
			throws AdviceApiClassDiagramExportFailedException, ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		ArgumentGuard.requireNotNull(diagramType, "diagramType");
		try {
			final var umlClassDiagram = UMLClassDiagram.fromGraph(graph, graph.getRefactoringName(), diagramType);
			final var umlClassDiagramPlantUmlStringWriter = new StringWriter();
			final var umlClassDiagramPlantUmlWriter =
					new PlantUMLClassDiagramWriter(umlClassDiagramPlantUmlStringWriter);
			umlClassDiagramPlantUmlWriter.write(umlClassDiagram);
			umlClassDiagramPlantUmlWriter.close();
			final var classDiagramSvgString =
					GraphPlantUmlSvgGenerator.generate(umlClassDiagramPlantUmlStringWriter.toString());

			final var classDiagramSvgDocumentBuilder = DocumentBuilderFactory.newInstance().newDocumentBuilder();
			final var classDiagramSvgDocument =
					classDiagramSvgDocumentBuilder.parse(new InputSource(new StringReader(classDiagramSvgString)));

			return classDiagramSvgDocument;
		} catch (Exception ex) {
			ex.printStackTrace();
			throw new AdviceApiClassDiagramExportFailedException(graph, ex);
		}
	}

	/**
	 * Exports a Mermaid Flowchart Diagram from a Refactoring Advice Graph (RAG).
	 *
	 * @param graph The Refactoring Advice Graph (RAG) from which to export a
	 *              Mermaid Flowchart Diagram. Cannot be null.
	 * @return An XML document that contains Scalable Vector Graphics (SVG).
	 * @throws AdviceApiWorkflowExportFailedException Thrown if the export failed.
	 * @throws ArgumentNullException                  Thrown if graph is null.
	 */
	public static Document exportMechanics(final Graph graph)
			throws AdviceApiWorkflowExportFailedException, ArgumentNullException {
		ArgumentGuard.requireNotNull(graph, "graph");
		try {
			return DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
		} catch (Exception ex) {
			ex.printStackTrace();
			throw new AdviceApiWorkflowExportFailedException(graph, ex);
		}
	}
}
