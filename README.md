# gUFO-XProc

A gUFO specification ontology of XProc Version 1.0, W3C Recommendation 11 May 2010. Namespace `https://hiltonroscoe.com/ns/gufo/xproc#`. Turtle prefix `xproc`. This is not XProc 3.0.

The gate is `com.hiltonroscoe.gufo:gufo-harness`. This repository does not vendor gUFO or the gUFO shapes. `Bundled.gufoOntology()` and `Bundled.gufoShapes()` supply them. Manifest and registry terms are `https://hiltonroscoe.com/ns/gufo/coverage#`, prefix `cov`, from `com.hiltonroscoe.gufo:gufo-coverage`. Clause and coverage individuals stay in this namespace. The spine declares `cov:clauseNumber` and does not import the vocabulary.

The pinned edition is `references/REC-xproc-20100511.html`. Errata published after 11 May 2010 are a citation. They are not a second file under `references/` and they do not upgrade the language. The gate re-extracts each `.html`, `.htm`, `.xhtml`, `.xml`, and `.txt` file under `references/` and compares it with `ontology/extracted-manifest.txt` and `ontology/provisions.tsv`.

Three individuals stay distinct: the pipeline document, the step declaration, and a run of the step. A step has ports, options, and connections. Each required standard step, from `p:add-attribute` through `p:xslt`, is a step declaration. `p:xslt` is one of them. It binds a stylesheet document on a port and is not a subclass of an XSLT template. A run of a step is an event.

The spine imports gUFO, markup, the information set, and XML Base. Appendix B.1 names XML Information Set (Second Edition), 4 February 2004, pinned at `gufo-infoset` main `79df01ee3c2f90f9bda295dac64bb0a4145d7ff6`. The undated `https://www.w3.org/TR/xml-infoset/` address is the link beside that dated entry. XML Base is the Second Edition, 28 January 2009, pinned at `gufo-xmlbase` main `01ead489206f6b923d4df7862adb85e6eabaf094`. `xmlbase:BaseUri` stays the quality. XPath is an alternative of 1.0 or 2.0, so XPath 1.0 is not imported and XPath 3.1 is not imported. XML 1.1 support is implementation-defined, so XML and Namespaces are not imported. No infoset class, URI class, second base-URI quality, or `xml1:Element` is redeclared.

```powershell
.\ci\gate.ps1
```

The gate is the OWL 2 DL profile, HermiT consistency and coherence, gUFO SHACL, the competency catalog, and a coverage entry for every leaf. A negative is an inconsistency probe or an asserted `owl:disjointWith`. The sibling checkouts are `../gufo-markup`, `../gufo-infoset`, `../gufo-xmlbase`, and `../gufo-citation`, at the commits in `ci/upstream.lock`. `../gufo-xpath1.0` is pinned there as the modeled XPath 1.0 edition and is not imported.

Definitions in the Turtle are original wording. `xproc:specQuote` is declared and unused.

When the gate fails, use `skills/ontology-inconsistency-triage/`. Fix a modeling error. Stop when the specification text does not force the reading.

```
references/REC-xproc-20100511.html   XProc 1.0, 11 May 2010
ontology/foundational.ttl            Phase 1 spine. Imports gUFO, markup, infoset, and XML Base. No domain class
ontology/foundational-abox.ttl       Phase 1 examples. Empty
ontology/pipeline.ttl                Phase 2. Document, declarations for the required steps, step, port, option, connection, run
ontology/pipeline-abox.ttl           The three individuals, plus one p:xslt step
ontology/alignment.ttl               alignsWith where the edition test failed
ontology/citations.ttl               Edition record. Not imported by the spine
ontology/clauses.ttl                 Leaf manifest
ontology/coverage.ttl                One Coverage- entry per leaf
ontology/extracted-manifest.txt      re-extraction of references/
ontology/provisions.tsv              requirement rows from that extraction
cq/                                  competency-question catalogs the gate executes
docs/clause-map.md                   edition table, then the phase map
eventb/                              Camille developments and the Event-B coverage registry
tests are under src/test/java
skills/ontology-inconsistency-triage/
ci/gate.ps1
```

Event-B reads the same pinned recommendation. The closure document is `ontology/pipeline.ttl`. It reaches gUFO, markup, the information set, and XML Base. XPath 1.0 is not imported, so its machines are not restated. Infoset (`80424e018064bd94ff35aa3b9848e4ab283a1396`) and XML Base (`817676fa74313c0919394b93e8be95b2975ce23c`) have no Event-B model to restate, and markup has none. A step run that delivers an information set, an empty for-each, a dynamic error outside a try, a step error raised by `p:error`, a try that discards its first output, an identity copy, a sink, a static stop, and a document load are the developments under `eventb/`. The ordered concatenation of a for-each, and the union of sibling output ports, are recorded because the checker rejects `∪`. The count's decimal text and the compare step's two outcomes are recorded for the same reason: the checker has no cardinality operator and rejects a disjunction. The registries are not imported by a reasoned module.

Write the clause map before adding a class. The spine declares no domain class. Do not fill it with a `gufo:Kind` of `gufo:Object`. For each construct that also exists in another ontology, record import, subclass, alignment, or citation in the module comment before the axiom. Do not add classes to another specification's namespace.
