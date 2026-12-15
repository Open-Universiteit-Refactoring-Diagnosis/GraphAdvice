# Open Universiteit Refactoring Advice: Release Notes

[Back to README](/README.md)

## 0.9.0

- Breaking Change: "getType" method in GraphNodeAttribute now returns the type node wrapped in an "Optional" instead of a nullable instance.
- Breaking Change: constructor of GraphNodeOperationParameter now accepts GraphNodeIdentifier instead of a primitive String for its name parameter.
- Breaking Change: constructor of GraphNodeIdentifier is now private, use the static method "computeIdentifier" instead. This ensures each RAG only has unique identifier nodes.
- Breaking Change: the workflow (sub)graph now has a GraphNodeRefactoringEnd as the end node. Cycles are now never allowed, including a loop back to the start node, which is replaced by the end node.
- Breaking Change: GraphWorkflowExplorer retired, methods moved to Graph itself (respect OO-programming).
- Breaking Change: abstract UML domain model for generating UML Class Diagrams. UML writers use this domain model instead of receiving a Refactoring Advice Graph (RAG). UML diagram representations have to extract the UML domain model items from the RAG first, and then be passed to a writer or UI.
- API for external software components enabling other applications or plug-ins.
- New argument guards: require array is not null or an empty array, require collection is not null or an empty collection.

## 0.8.0

- Improved text generation.
- Links to code source files.
- Display Class Diagram and generated text in Refactoring Advice view of the Eclipse plug-in.

## 0.7.0

- An Eclipse Plug-in for demonstrating the capabilities of the Refactoring Advice Graph concept.

## 0.6.0

- Added the Program Location node that can be associated with code (AST) nodes.
- Reorganised and expanded the software documentation.
- Introduced the NLPProcessor abstract class for providing natural language refactoring advice.
- Introduced the NLPConcatenationProcessor implementation of NLPProcessor for providing natural language refactoring advice by concatenating sentence elements that are collected through a Refactoring Advice Graph's nodes.
- Introduced the GraphHtmlWriter for writing refactoring advice with HTML.
- Introduced the GraphHtmlTextWriter implementation of GraphHtmlWriter for writing refactoring advice in natural language with HTML, including links to referred syntax elements.
- Introduced Natural Language Processing through natural language grammar syntax trees with NLPGrammarProcessor.

## 0.5.0

- Added code nodes for representing field access.
- Introduce formal Identifier node for code symbols such as attributes/fields and operations/methods.
- Operation Parameters now (also) a chain of nodes.
- Packages are now trees within the Refactoring Advice Graph.
- Get nodes from a graph by a path specification.
- Several fixes and enhancements in Mermaid Flowcharts and PlantUML Class Diagram writing.

## 0.4.0

- Breaking change: moved code nodes that concern classes to their own classes name space.
- Breaking change: moved code nodes that concern operations to their own operations name space.
- Expanded the Refactoring Advice Graph model with more fine-grained code nodes such as blocks inside an operation and statements inside a block.
- Improved the PlantUML Class Diagram feature: now also supports inner classes.
- Added support for risk Changed Nested Relationship.
- Added test case for the "Move Method" refactoring, including JSON and required fixes in the model and flowchart, UML generation.
- Added JSON Schema generation for serialisation and deserialisation of representations of Refactoring Advice Graphs in JSON.

## 0.3.0

- Ensured that Javadoc is included in the Maven Package for distribution.
- Modified PlantUML Class Diagrams to show whether items have been added and whether they carry a risk.
- Added a feature for writing RAGs as a text advice, using concatenation of phrase parts.

## 0.0.2

- Enhanced feature for writing RAGs to Mermaid Class Diagrams.
- Added a feature for writing RAGs to PlantUML Class Diagrams.
- Added Risk nodes.
- Localisations of node captions.

## 0.0.1

- Initial project setup.
- Added a Refactoring Advice Graph model.
- Added the Force Directed Layout algorithm for drawing RAGs.
- Added an unfinished implementation of a Global Ranking Layout algorithm for drawing RAGs.
- Added a feature for drawing RAGs to an image and/or writing them to an image file.
- Added a feature for reading RAGs from JSON.
- Added a feature for writing RAGs to JSON.
- Added a feature for writing RAGs to Mermaid Class Diagrams.
- Added a feature for writing RAGs to Mermaid Flowcharts.