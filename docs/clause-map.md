# Clause-to-phase map

XProc Version 1.0, W3C Recommendation 11 May 2010. Pinned copy: `references/REC-xproc-20100511.html`. This is not XProc 3.0. Errata published after that date amend the recommendation and are a citation in `ontology/citations.ttl`. They are not a second pinned file.

Appendix B.1 names XML Information Set (Second Edition), 4 February 2004. The undated address `https://www.w3.org/TR/xml-infoset/` is the link beside that dated entry, not a different edition. That dated edition is `gufo-infoset` main `79df01ee3c2f90f9bda295dac64bb0a4145d7ff6`. The spine imports it.

XML Base is cited as the Second Edition, 28 January 2009. The import pin is `HiltonRoscoe/gufo-xmlbase` main `01ead489206f6b923d4df7862adb85e6eabaf094`. `xmlbase:BaseUri` stays the quality. This ontology does not declare a second URI class or a second base-URI quality. `xml1:Element` stays undeclared.

Section 3 says XProc is intended to work with XML 1.0 and XML 1.1, and support for pipeline documents written in XML 1.1 is implementation-defined. Section 2.6 says a processor uses XPath 1.0 or XPath 2.0, and when `xpath-version` is absent the version is implementation-defined.

| Construct | Cited edition | Modeled edition | Relation |
|---|---|---|---|
| Information set | XML Information Set (Second Edition), 4 February 2004 | the same string | Import `https://hiltonroscoe.com/ns/gufo/infoset#`. Do not redeclare an information item. |
| XML Base | XML Base (Second Edition), 28 January 2009 | the same string | Import `https://hiltonroscoe.com/ns/gufo/xmlbase#`. `xproc:PipelineDocument` is a subkind of `xmlbase:XmlDocument`. No URI class and no URI individual. |
| XPath | XPath 1.0 (16 November 1999) or XPath 2.0 (23 January 2007); absent `xpath-version` is implementation-defined | XPath 1.0, W3C Recommendation 16 November 1999 | Citation and `markup:alignsWith`. Not an import of XPath 1.0. Not an import of XPath 3.1. Not a subclass of an XPath 1.0 expression. |
| XML | XML 1.0 Fifth Edition (26 November 2008) or XML 1.1 Second Edition (16 August 2006) | XML 1.0 (Fifth Edition, 26 November 2008) | Citation and `markup:alignsWith` the document. Not an import. Not a subclass of `xml1:Element`. `xml1:Element` is not redeclared. |
| Namespaces | Namespaces 1.0 Third Edition (8 December 2009) or Namespaces 1.1 Second Edition (16 August 2006) | Namespaces in XML 1.0 (Third Edition, 8 December 2009) | Citation. Not an import. |
| XSLT | XSLT 1.0 (16 November 1999) or XSLT 2.0 (23 January 2007) | no ontology of those editions | Citation. `p:xslt` is one required standard step. It binds a stylesheet document on a port. It is not a subclass of an XSLT template. No XSLT template class is imported. |
| XDM, functions, serialization | 23 January 2007 editions | the shared IRIs are the 3.1 owners and have no repository for 2007 | Citation. Not an import. No node, item, or sequence class. |

| Phase | Module | What it holds |
|---|---|---|
| P1 | `ontology/foundational.ttl` | Spine. Imports gUFO, markup, the information set, and XML Base. No domain class. |
| P2 | `ontology/pipeline.ttl` | The pipeline document, the step declaration, the step, ports, options, connections, and a run of a step. |

The leaf enumeration is `ontology/clauses.ttl`. Coverage is `ontology/coverage.ttl`. Every leaf is `owningPhase "P2"`. The Phase 1 gate asks only for phase P1, so the spine stays free of domain classes. The pipeline gate is global.

Three individuals, and they are not the same:

- `xproc:PipelineDocument` is an object, a subkind of `xmlbase:XmlDocument`. It is not an information item and not an XML element.
- `xproc:StepDeclaration` is a type. It categorizes `xproc:Step`. A declaration is not a step.
- `xproc:StepRun` is an event. A run of a step is that event.
- `xproc:Step` has ports, options, and connections. Each required standard step in section 7.1, from `p:add-attribute` through `p:xslt`, is an instance of `xproc:StepDeclaration` and a subkind of `xproc:Step`. `xproc:XsltStep` is the `p:xslt` one. The stylesheet is `xproc:StylesheetDocument` on `xproc:StylesheetPort`, mediated by `xproc:Connection`. The pipeline document, that declaration, and the run stay three individuals. The run stays an event.
- `xproc:Option` is a quality. Its value uses `xproc:hasOptionValue`, a subproperty of `gufo:hasQualityValue`.
- `xproc:Connection` is a relator. It mediates two endurants. It is not the element.

A recorded leaf names the procedure, the registry, or the edition that is not imported. A `MUST` sentence is not closed by a boilerplate rationale.
