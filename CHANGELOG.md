## Change log
### 1.42.1  (20261204)
One library raised and the workaround it made unneeded taken out, and installers that the homepage can
link to once. **Patch**: nothing a user does changes, and there is no new API.
* **Dependencies**
  * wurcsframework 1.3.3 → 1.3.4. It no longer prints every mass it calculates to standard output, so
    the temporary swap of `System.out` around `WURCSMassCalculator` in `SUBSTAnalyzer` is gone (#334,
    #419). The swap covered one caller only: a test run on 1.42.0 still printed 5,531 bare masses, and
    one on 1.42.1 prints none. 1.3.4 also counts implicit hydrogens differently for Cl, N, P, S, Se and
    Te; the masses of residues carrying N, S, P and Cl substituents are unchanged. It does not change
    #346: G19350QA still reads in about 10 s
* **Release**
  * Each release also carries its five installers under names without the version -
    `GlycanBuilder2.ARM64.dmg`, `GlycanBuilder2.X64.dmg`, `glycanbuilder2_amd64.deb`,
    `glycanbuilder2.alma9.x86_64.rpm`, `glycanbuilder2.alma10.x86_64.rpm` - so
    `releases/latest/download/<name>` always reaches the Latest release, and the homepage's download
    links need no change per release (#417, #418)

### 1.42.0  (20261203)
Methyl-phosphate (PMe) is carried through GlycoCT and counted in a composition, now that the libraries
underneath know it: MolecularFramework 1.0.1, glycanformatconverter 2.10.6, ResourcesDB 1.0.1 and
GlycanCompositionConverter 1.1.1. **Minor rather than patch**: there is new public API
(`CompositionOptions.PME`, `CompositionSubstituent.PME`), and the composition dialog offers counts it did
not. The maintainer decided on 2026-12-03 to take PMe in a composition here rather than with the rest of
#100 in GB3.
* **GlycoCT**
  * A PMe is written to GlycoCT as `methyl-phosphate`, and read back from it as PMe (#411). The export
    came back empty, and GlycoCT naming one could not be read: MolecularFramework had no such
    substituent, and ResourcesDB no template to translate it through (glycoinfo/ResourcesDB#2)
* **Compositions**
  * A composition counts PMe on its own, as it counts sulfate, phosphate and O-acetyl: on any of its
    monosaccharides, at a position not known. It is written exactly as GlycanCompositionConverter 1.1.1
    writes it - `Hex:1|PMe:1` is `[axxxxh-1x_1-5_?*OPOC/3O/3=O]` - weighs what WURCSFramework says, and
    reads back (#412, #413)
  * The composition dialog offers sulfate, phosphate, methyl-phosphate and O-acetyl again, below the
    monosaccharides, under "Substituents (on any monosaccharide, at a position not known)"; their fields
    had been commented out, so none of them could be counted from it. Pyruvate and phosphocholine, which
    cannot be written, stay out (#412, #414)
* **Dependencies**
  * MolecularFramework 1.0.0 → 1.0.1, ResourcesDB 1.0.0 → 1.0.1, glycanformatconverter 2.10.5 → 2.10.6.
    Each only adds methyl-phosphate; nothing else they read or write changes

### 1.41.0  (20261129)
Every bug reported since 1.40.0 that could be fixed without a decision of the maintainer's, and the ones whose
decision has been made - more than 80 pull requests. **Minor rather than patch**: structures GlycanBuilder2 used to read or
write as something else are now refused with the reason (a septanose, a reduced ketose, monosaccharides with no
linkage, stereo known only in part, an internal repeat WURCS cannot write); the GUI offers only what can be written
to WURCS; masses change where they were wrong; and there is new public API (`GlycanSelection.structuresIn`,
`GWSParser.readNumbered`, `CompositionSubstituent`). The rule throughout, the maintainer's: what GlycanBuilder2
cannot represent is refused, saying why, never read or written as something else.
* **Masses that were wrong**
  * An open-chain acid - aldonic, aldaric, keto - is read as its alditol with the carbons that are oxidised, and
    weighs what it is (#341); a carbonyl that is not a ring's anomeric carbon is weighed and written as one, so an
    open-chain ketose is no longer an alditol (#342)
  * A pyruvate acetal weighs the molecule it is made from, one hydrogen more (#343); a nitrogen or a sulfur in
    place of the ring oxygen takes a hydroxyl's place (#345)
  * A copy keeps what its linkages are made of and its alditols: a cloned O-methylated structure weighed an
    oxygen light (#281)
  * A heptopyranose has six derivatization sites (#283); the dictionary's rows are recounted from the structures
    they write, and rows no reader could take back are corrected (#273, #350)
  * Glycerol is read, weighed, written and drawn, and an alditol inside a chain is weighed as one
  * The 4-deoxy pentose is a pyranose: it has no O4 to close a furanose (#386)
* **Reading WURCS**
  * Stereocentres of unknown configuration (`x`) are read (#265); a skeleton whose centres are known only in
    part, which no name says, is refused (#327); a double bond of unknown geometry is refused, saying so (#266)
  * A ring closing on a carbon not known is read as the ring, not as an anhydro beside it (#259, #239, #257)
  * A double bond stays on its residue (#292); a deoxy at a carbon not known, and C-linked methyl and
    hydroxymethyl groups, are read
  * A sialic acid keeps its nitrogen, and a second N-linked group stays N-linked (#318, #319); L-cymarose reads as
    L-Dig with its 3-O-methyl (#312); a hept-2-ulose is no longer read as an aldohexose (#310); a ketose with a
    deoxy C1 is that ketose (#354); sucrose, and anything joined anomeric carbon to anomeric carbon, opens (#357);
    a group on the anomeric carbon of the reducing-end residue is read (#238)
  * Repeats: an internal repeat is read and written as it is, and one WURCS cannot write is refused (#269);
    with a side chain (#268), with alternative positions (#270), of one residue (#264), and closed when read
    from GWS (#301)
  * Invalid WURCS is refused, naming what is wrong (#236), checked beside the conversion rather than before it:
    the 78-residue G19350QA reads in 11.5 s rather than 18.7 s, still 1.6 times 1.40.0's, the rest being
    WURCSFramework's validator (#346); the refusal quotes the WURCS once (#335); the conversion's raw exceptions are
    named, from N. Edwards's patches (#227, #123)
  * Refused, with the reason: a ring larger than a pyranose (#344); a deoxy heptose no dictionary names, which
    was read as a residue that weighed nothing (#282); several monosaccharides with no linkage between them, which
    are separate molecules rather than a composition (#404)
* **Writing WURCS**
  * Residues named by a configurational prefix - araHex, lyxHex and the rest (#260, #261), the heptoses and
    octuloses named by two (#275), the tetroses Thr and Ery (#285) - are written
  * Every residue in the configuration it is drawn in (#313), a generic residue's D or L on the centre that
    decides it (#314), relative stereo the way round it was read (#286), a ring whose anomeric carbon is `?`
    with its type's (#332), a group at position N on the amine's carbon (#222), MAPs in WURCSFramework's normal
    form, and a residue bonded at a carbon its parent has and it does not (#249)
  * A reduced ketose is refused: reducing it makes two compounds, which no residue is (#364)
  * Why a structure has no WURCS is said to whoever asked (#276)
  * A composition writes what glycompconverter writes: sulfate, phosphate and O-acetyl counted on their own,
    the 4-O-methyl hexose, the 4-deoxy pentose; pyruvate, phosphocholine, dHexA and the lactonised sialic acids
    are refused, naming them (#220)
* **GWS and files**
  * The residue names this application writes are read back (#256); files written before the double dash open
    (#274); an aglycon is read by the whole of its name and written as typed (#305)
  * The GWS GlycanBuilder2 writes for a cycle or for nested repeats is read back, and a structure that still
    cannot be read is named - "Structure 2 of 3 could not be read (...)" - rather than failing the file with the
    parser's sentence or vanishing from a workspace (#394). What GWS cannot hold at all is #397, GB3
  * A sequence export keeps the `.txt` it was given (#237)
* **Copy and paste**
  * Paste within the application takes the structures that were copied, not their GWS, so partly known stereo,
    an antenna's candidate parents, a probability and a cycle survive it (#370)
  * A copy keeps what joins its residues other than through the tree (#340); a bridge stays a bridge and a
    non-reducing sugar its pair (#242, #362); a substructure pastes as a structure of its own (#241); a residue is
    copied with the reducing end it stands on (#240); the clipboard's picture draws antenna lines and the
    reducing end (#231); G63532WE copies and pastes (#249, #247)
* **Drawing**
  * SNFG: a residue without a symbol keeps its letter and has room for its name (#250, #251, #262); one absent
    from the table is the white pentagon, and Hept is a saccharide (#248, #254, #255); one with no symbol takes its
    generic type's white symbol (#279); a deoxy stays on its residue and is named in the footnote (#258, #263);
    the footnote names a residue from the residue (#307); the divided triangle is coloured on the right however a
    structure is drawn (#83)
  * A composition is drawn in one order however it was made (#235); uncertain terminal residues can share a
    position (#230); the canvas keeps painting when a structure cannot be weighed or drawn (#267)
  * An SVG has no clip-paths, which PowerPoint dropped on ungrouping (#187); the GAG templates are sulfated where
    a hydroxyl is free, and draw L-IdoA (#330)
* **The GUI**
  * Only what can be written to WURCS is offered (#315); a substituent is offered only the carbons that can take
    it, and is never dropped (#320, #321, #323); the chooser's tabs say which residue an Assigned placeholder is
    (#252); "Unknown" is shown as "Others" (#182) and "Assigned" as "Pentagon"
* **Also**
  * WURCSFramework's warning about a repeat it reads correctly is quiet (#228); Api's default L is explained,
    since it writes what IUPAC calls D-apiose; deoxyribose is named 2-deoxy (#402)

### 1.40.0  (20260815)
Compositions, found by comparing this library against glycanbuilder2web rather than by the suite.
**Minor rather than patch**: the Muramic Acid count builds a different residue than it did, so a mass and a
composition search both change.
* **A composition containing sialic acid exported as an empty file** (#219), through four releases. The
  residue type is called `NeuAc` and composition WURCS calls it `Neu5Ac`, and nothing on the road between
  them translated - so `named()` returned null, the count threw, and the writer reported it and handed back
  an empty string
  * **Not fixable by renaming.** `Neu5Ac` is already a residue type of its own, declared in
    `conf/compositions` - a third residue dictionary that also feeds `ResidueDictionary`. Adding it as a
    synonym of `NeuAc` shadows the real type: measured, it broke the position rules, and was reverted. So
    the table lives in the composition encoder, which is also where glycanbuilder2web has always kept its
    own copy of it, and why that application was never affected
  * Thirteen of the composition counts write where eleven did, and a sialylated composition writes the same
    WURCS glycanbuilder2web writes for it
  * **The test that should have existed** walks every count `CompositionOptions` has. The encoder's own
    tests ask for a residue *by the encoder's own name*, so only names it already knows can appear in one -
    which is exactly how this survived: the single assertion that went through the application's path used
    Hex and HexNAc, the two residues whose names happen to agree. *A test that builds its input the way the
    code under test likes it will not find a fault on the way in.*
* **"Muramic Acid" built an N-acetyl muramic acid** (#221). The dialog said Mur and the count built MurNAc -
  heavier by C₂H₂O - so the mass shown and the composition searched were both for a residue nobody had
  asked for. Both residues exist and both write; this is the one on the label
  * **The one change here that alters a number a user sees.** Saved work is unaffected: a composition
    already saved holds a `MurNAc` residue and still does. Only what the Mur count builds from now on
    changes
* **An export that produced nothing says why.** The reason existed and was being thrown away - a writer
  reports `A composition cannot be written in 'MeH'` before returning an empty string, and the warning that
  followed could only say that N of M structures "were left blank". Both warnings carry the reasons now
  * Read from `LogUtils`, where the writers already put it. A narrow arrangement - it works because a writer
    reports immediately before returning, on the same thread - so the reason is cleared before each
    structure rather than trusted to be fresh, and the test holds that weak point rather than the happy path
* **A release attaches installers and nothing else that happens to be in the run.** The download pattern
  said "everything except the Windows installer", which was true of the four installers until the test job
  began uploading its surefire reports into the same run - ninety-two report files went to the 1.39.0
  release. Named rather than excluded now, and the attach step selects by extension

### 1.39.0  (20260815)
A code review, a regression 1.37.0 had shipped, and the reason neither had been caught: the release path
was not running the tests. **Minor rather than patch** - `SecureXml`,
`GlycanBuilder.saveToItsOwnFile` and `GlycanBuilder.exportSequenceTo` are new public API, and saving,
exporting, reading XML and attaching a substituent all now refuse or allow things they did not. A
consumer relying on any of those would see the change.
* **The tests gate the release** (work package F, taken first). All four installer workflows build with
  `-DskipTests` and `release.yml` only waited for them, so 1.36.0, 1.37.0 and 1.38.0 were all published
  without a single regression test having run in CI. The suite was run by hand beforehand, which is a
  habit rather than a gate
  * `tests.yml` runs it headless, uploads surefire's reports whatever the outcome, and every installer
    job now `needs: test`. It also runs on pull requests to `master` and `develop`, so a failure is found
    before somebody dispatches a release rather than during one
  * Taken before the five faults below because it is why they could ship. Fixing them without the gate
    would leave the next one the same road
* **The XML readers read only the document they were given** (#E). Both resolved external entities, so a
  document could name a file and have its contents substituted into the parse. Measured, with an entity
  pointing at a temporary file: `XMLUtils.read` returned the file's contents and `SAXUtils.read` handed
  them to the handler. The same configuration issues network requests from a document, so the reach was
  never the local disk alone
  * Not the XXE work in 1.35.2 - that was `GlycoCTParser` refusing a `DOCTYPE` for one format, and left
    these two helpers, which everything else goes through
  * Nothing this application reads as XML declares a `DOCTYPE`, so the strongest setting was also the
    compatible one: one is refused outright, which removes entity substitution rather than restricting
    it. It fails closed - a parser that cannot be told to be safe is not returned
* **A save that did not happen is not reported as one**, through the model and through the caller. Two
  faults needing two fixes: `save` called `setFilename` before writing anything, and that sets
  `was_saved` and clears `has_changed` as a side effect; and `onSave` discarded the result and returned
  true, which is the branch "Save changes?" takes on exit, so an I/O failure let the application close
  over work that had never been written
  * **The destination is replaced rather than written into.** Copying the finished bytes into it
    truncates first, so a failure partway through left the last good save partial or empty. A temporary
    file beside the destination is moved over it instead, atomically where the filesystem offers it
  * **A replacement says what the file it replaces said about who may read it** - mode, owner, group, the
    ACL and any extended attributes. A move puts a new file in place of the old one, and a fresh
    temporary file is owner-only: measured, a destination at `rw-r--r--` came back `rw-------`, and a
    group set for a team came back changed with an identical mode. Where that cannot be reproduced the
    save fails and the document stays dirty, rather than falling back to a copy that could truncate
  * **A save through a symbolic link writes into what it points at.** Opening a file for writing follows
    a link; replacing it does not, so a save left a regular file where the link had been and the real
    file holding the previous contents - reported as a success. A loop of links, or a chain longer than
    thirty-two, is refused with every link left as it was
  * The temporary file is cleaned up on every path, and `FileUtils.copy` no longer leaks the source
    channel when the destination cannot be opened
* **A file that will not read does not take the open document with it** (#C). `open` caught the parse
  failure and called `init()`, which clears the document, so a malformed file lost whatever was on screen
  and "Open additional document..." destroyed the document it was meant to be adding to. Nothing needed
  tidying: the parse builds a list of its own and only then hands it over
* **A failed sequence export says so** (#D). It returned true regardless, so an export that wrote nothing
  reported success - and made a liar of the warning that follows it, whose purpose is to say which
  structures did not come out. The graphical formats had always returned their real result
* **An acyl may substitute the amine a residue already carries** (#211), which 1.37.0 had begun refusing.
  `GlcN`'s 2 is left out of its linkage positions because the amine is there, and the position rules
  enforced that list against every child - so acylating the amine, which is how a GlcNAc is built up a
  step at a time, stopped working. Measured: `GlcN.addChild(Ac, '2')` wrote exactly GlcNAc's WURCS on
  1.35.2 and 1.36.0, and was refused on 1.37.0 and 1.38.0
  * *"Glc + 2N → GlcN + 2Ac → GlcNAc となり、Glc の C2 位の OH が、NHAc に置換され、GlcNAc となります"* -
    I. Yamada, 2026-08-15. The position names the site, and what sits there is the group being modified,
    which is how the exporter has always read it
  * Both halves of the rule are read from the dictionary rather than derived - the IUPAC name says where
    the nitrogen is, and the type offers `N` among its positions when it has room. `GlcNAc` does not, so
    its 2 stays shut. This corner has now taught twice that chemistry reasoned about instead of declared
    comes out wrong here; the bridge exemption was the first time
* **Copying a structure copies all of it** (#211). `cloneSubtree` rebuilt the copy through `addChild`, so
  a structure holding two children at one position lost one during the copy - silently, and
  `Glycan.clone()` is copy-and-paste, undo and redo. A copy makes no new claim about a molecule; reading a
  file was always on that side of the line and copying belongs there too

### 1.38.0  (20260815)
The tracker was re-checked against the code first, and the gap between them turned out to be the largest
thing on the list: nine issues were marked fixed and still open, and two faults that had been measured
were filed nowhere. Those were dealt with before any code was written, and the release is what came out
of the reordering.
* **An m/z weighs its adduct the way it weighed the structure** (#203). 1.36.0 brought the neutral mass
  under `MassOptions.ISOTOPE` and stopped at the ions, so an average neutral mass could arrive carrying a
  monoisotopic adduct - a figure that is neither, and plausible at every digit anyone would check
  * `IonCloud` captured an adduct's mass when the ion was *set*, which is always the monoisotopic
    figure, and `computeMZ` only added the total it had been handed. The adduct was decided before
    anything knew which table the answer wanted
  * **Nil for sodium, +0.135 per potassium, +0.484 per chloride, and negative for lithium**, since ⁷Li is
    the monoisotopic mass while ⁶Li pulls the average below it. The test is written on potassium and
    chloride for that reason: sodium has one stable isotope, so a sodiated m/z - the default - was right
    by accident throughout, and a test on it would have passed before the fix. Sodium is in there as the
    control that says so
  * A charge added with an explicit mass, a neutral exchange, keeps the mass it was given. There is no
    second figure for it and inventing one would be worse
* **A repeat unit keeps the position it closes on** (#204). `l1-m3~n` was read in and written back as
  `l?-m3~n`, while every other linkage in the sequence survived
  * `?` is not a rounding of `1`. It is the sequence saying the position is unknown, about a position the
    input had stated, so the export said less than the import did and said it in a form that looks
    deliberate
  * Dropped on the way in, and one line. `addChild` rebuilds a linkage from its bonds and ends by taking
    the child's own anomeric carbon; the closing repeat marker is created fresh and has none, so the `?`
    it was born with was written over the position that had just been worked out. The opening marker was
    always given its position before being added - only the closing side was missing that, which is why
    one end of a repeat survived and the other did not
* **Branches are drawn in the numeric order of their linkage positions** (#29), so a bisecting GlcNAc at
  4 sits between the 3- and 6-antennae rather than above both of them
  * Every ordinary monosaccharide is placed straight out: the placement rules that pick a side from the
    position apply to substituents - `(!cs)` reads "child is not a monosaccharide" - so a saccharide
    child falls through to the catch-all, in the SNFG and CFG dictionaries alike. All of a residue's
    branches therefore arrive in one region and were stacked in the order the children happened to be
    stored. Attaching one to a finished core appended it, so it was stacked last, which is the far edge
  * That is why the report is phrased as "if you add it after drawing": the same molecule imported from a
    sequence drew correctly, because the sequence listed the children differently
  * Ascending, in all four orientations - which is what three of the four were already doing for a plain
    biantennary core, so a middle branch moves into place and nothing already right moves at all.
    Measured, default orientation: 6-antenna at y=30, bisecting GlcNAc at y=82 level with its β-Man,
    3-antenna at y=134, which is the arrangement DrawGlycan-SNFG gives
  * An unknown position sorts last and keeps the order it came in. There is nothing to compare it with
* **A failed export says so once** (#183). The export wrote every structure for the file and then wrote
  them all again to find which had come out empty, and one failure is already two windows - the message,
  then the stack - so the second pass produced a second pair
  * **The sequence in the report no longer fails.** `WURCS=2.0/1,1,0/[A111h]/1/` writes back unchanged, so
    those steps produce no dialogs at all now. The doubling was still there to be read, and would have
    doubled the next failure, so it is fixed rather than closed as not-reproducible
* **A bridge's label has the same room on every side** (#88). The area cleared behind it was the glyphs'
  bounds cast to `int`, which truncates the origin one way and the width the other
* **The CFG hat diamonds no longer take an angle they never used** (#83). Removing it does not answer
  whether the symbol looks wrong, which is what the reporter was asked; it removes a parameter that
  claimed to matter and did not
* `TRIAGE.md` carries the order the work was taken in and why, and
  `docs/linkage-positions-and-anomers.md` corrects what the placement dictionaries actually say - both
  rules are about substituents, not saccharides. The earlier, wrong reading is recorded rather than
  removed, because it is the kind of mistake that document exists to stop

### 1.37.0  (20260814)
Everything at the top of the triage list, in both bands: a wrong answer nobody can see is wrong, and
work that quietly disappears.
* **The same linkage position could be given to two children** - a Man with two branches both at 4,
  which is not a molecule. It draws, and the WURCS export then writes nothing, which is how it was
  usually noticed (#34)
  * The linkage dialog had learned to filter its list in 2021 and the model had not, so a structure
    drawn through the dialog obeyed rules a structure built any other way did not
  * The rule is about the carbon rather than about what hangs off it: a methyl at 4 and a branch at 4
    are the same claim on the same atom
* **All the rules about which positions take a linkage are in the model now**, and the dialog shows
  what they say rather than working it out again
  * **The residue type's list** knows what the sugar is made of - GlcNAc omits 2 for its N-acetyl,
    Xyl has no 6 - and whether a built-in substituent closes its position is a chemical judgement made
    per residue rather than a rule to be derived. GlcA keeps 6 open, because a carboxyl can be
    esterified. 47 of the 134 types declare no list at all, and no list means no constraint
  * **The ring** occupies a position: 5 or 6 for a pyranose, 4 or 5 for a furanose, depending on where
    the anomeric centre is. An open chain closes nothing
  * **An alditol** has no ring and no anomeric centre, so its 1 is an ordinary hydroxyl and does take
    a bond
  * **A bridge is exempt, deliberately.** It may attach at the anomeric carbon, which no list offers,
    and 1,6-anhydro does - enforcing the list against it stopped that structure round-tripping, which
    is how the exemption was found
  * `docs/linkage-positions-and-anomers.md` writes all of this down, chemistry and attribution
    included, because reading the code says what it does rather than whether that is right
* **An anomeric configuration is no longer drawn where there is no anomeric centre.** An alditol or an
  open-chain form has nothing for α or β to describe; drawing one states something untrue, and drawing
  "?" would say it is unknown when it is absent
* **An exported picture brings no background with it** (#186, #188)
  * PNG carries an alpha channel and the renderer could always paint without a background - the export
    simply never asked, passing opaque for every format alike. BMP and JPEG keep theirs, having
    nowhere to write transparency
  * SVG was worse than one rectangle: the renderers clear behind text so it stays legible over a bond
    line, and `clearRect` on an SVG surface paints the background colour rather than removing
    anything, so every character carried its own white patch. Measured, white rectangles 9 to 0, with
    the residues' colours held by a test of their own - the way to pass "no white" is to stop painting
* **Three ways a document lost what was in it**
  * Closing a saved file asked where to put it, the prompt calling Save As outright for a document
    whose filename was in the title bar (#106)
  * Merging a file in left the document counted as unchanged - `setFilename` clears the changed flag
    as a side effect - so no asterisk appeared, Save stayed disabled, and closing threw the merge away
    without asking. It took the merged file's name too, which would have made a later Save write over
    a file nobody had edited (#178)
  * An imported sequence inherited the reducing end last chosen in the dialog, which with "Remember
    files after restarting" outlived the session: a WURCS that named no aglycone arrived carrying
    somebody's -Asn from a previous sitting (#179)
* **A failed vector export says so** rather than writing a 0-byte file (#185). The underlying failure
  was reported on Windows and does not reproduce here, so this fixes the silence rather than the cause
* #67, #150 and #158 were found already fixed while the list was being reproduced, and are closed with
  the measurements. #66 does not reproduce either and awaits a retest

### 1.36.0  (20260814)
The first pass of a triaged issue list, and the four things at the top of it. Reproducing the list
first found three issues already fixed and still open (#67, #150, #158), now closed with the
measurements, and one half fixed (#125).
* **Two monosaccharides were drawn as the same symbol.** CFG tells Tal from All, Tag from Psi and
  TalNAc from AllNAc by the pattern inside the symbol and by nothing else, and the renderer had a
  case for neither `v_stripes` nor `h_stripes` - so the fill fell through every branch and nothing
  was painted inside the outline (#132)
  * Three bars with two gaps, clipped to the symbol's own outline, so a circle gets stripes with
    circular ends and a square gets square ones
  * The test asserts the drawn image rather than the shape returned - a fill that is right and then
    clipped away is still a blank symbol - and asserts that the stripes exist *separately* from the
    pair differing, since Tal is green and All is blue and a comparison of the two passes the moment
    the colours do
* **A composition can be exported to WURCS** (#107). It used to write an empty file: the ordinary
  encoder cannot express a composition, there being no linkages to encode, and nothing was put in
  its place
  * Composition WURCS is that place - it names the residues and says nothing is known about what
    joins them, and it is what GlyTouCan and GlyCosmos match a composition against
  * **Nothing in this decides the order residues appear in.** For Hex₅HexNAc₄Neu5Ac₂dHex₁ the
    canonical order is Neu5Ac, dHex, HexNAc, Hex - neither alphabetical, nor by count, nor the order
    counted in. The composition is built as unconnected nodes and handed to the same
    `SugarToWURCSGraph`/`WURCSFactory` path every other WURCS takes, and the normalizer decides. A
    WURCS that is correct but not canonical matches nothing in a database and looks right while
    failing, so re-deriving that ordering was avoided rather than attempted
  * The approach [glycompconverter](https://gitlab.com/glycoinfo/glycompconverter) takes,
    reimplemented against libraries this project already depends on - **no new dependency**. Split so
    it can be lifted out later: `CompositionToWURCS` and `CompositionResidue` know nothing of
    GlycanBuilder2, and `GlycanComposition` is the whole of what does
  * The expected strings in the test are that implementation's, pinned residue by residue - twelve
    of them, all matching
* **`MassOptions.ISOTOPE` is read** (#127). It could be set to `AVG`, the Mass options dialog offered
  it, and nothing looked at it: every mass came from the monoisotopic figure, while each residue had
  carried its average mass alongside all along
  * The choice now reaches the residues, the water taken off per bond, an alditol's hydrogens and the
    derivatization. All of it or none: residues from the average table with methyls from the
    monoisotopic one would give a figure that is neither, and plausible at every digit that matters
  * Measured against literature rather than against itself - glucose 180.156, Man₃GlcNAc₂ 910.82 -
    and the monoisotopic answers are unchanged, which is the half that matters more
  * **Still monoisotopic: the ion adducts.** `IonCloud` fixes an ion's mass when the ion is set
    rather than when the mass is computed, so an m/z built on an average neutral mass carries a
    monoisotopic adduct
* **A failed vector export says so** (#185). The transcoders report a failure by logging it and
  returning null, and that null was written - so a PDF or EPS that could not be made arrived as a
  0-byte file with no message, which looks like a successful export of an empty picture
  * The failure itself was reported on Windows and does not reproduce here: with the pinned batik
    1.19 and fop 2.11 all five formats write on macOS. This fixes the silence rather than the cause
* `TRIAGE.md` records what to work on next and, more usefully, how that is decided - by what a wrong
  answer costs the person receiving it, with silence outranking severity and a verified claim
  outranking a plausible one

### 1.35.2  (20260812)
* **A sequence could make the parser go and fetch what it named.** Three of the formats the library
  accepts are XML - `glycoct_xml`, `cabosml`, `glyde` - and JDOM's `SAXBuilder` reads them, resolving
  external entities as it meets them. A document declaring an entity with a `SYSTEM` identifier
  therefore had the process open whatever that pointed at, mid-parse (CVE-2021-33813)
  * Measured through the public entry point: `importFromString(document, "glycoct_xml")` opened a
    `file://` path the document chose, by way of `SugarImporterGlycoCT.parse` ->
    `XMLEntityManager.startEntity` -> `FileURLConnection.getInputStream`. Whoever supplied a sequence
    decided what was read and what was connected to - which anywhere sequences arrive from outside,
    a server most of all, is the whole of it
  * **There is no version to move to.** The advisory's fix is `org.jdom:jdom2:2.0.6.1`, and
    MolecularFramework and resourcesdb are compiled against `org.jdom` - a different package - so the
    coordinate in use has no patched version at all and a dependency bump cannot reach it. Getting
    off it is filed as #175
  * The document type declaration is refused before the parser sees it. A DTD is the only way to
    declare an entity and the specification spells the declaration exactly one way, so this leaves no
    other route to one
  * **Reading and writing the XML formats is unaffected.** Only a document carrying a declaration is
    refused, and the library's own output carries none: measured, GlycoCT XML and Glyde II both write
    and read back unchanged, as does GlycoCT condensed. Nothing was added to the writing side
  * The test asserts that nothing is fetched rather than that the read failed - a read can fail on its
    own account long after the parser has been off to collect what it was pointed at. A server is put
    on loopback where the document points and the assertion is that it is never called

### 1.35.1  (20260812)
* **Check for Updates could not reach GitHub from an installed copy**, reporting a
  `handshake_failure` while a browser on the same machine loaded the same page. The runtime image
  the installers ship is built by `jlink` from a named list of modules, and `jdk.crypto.ec` was not
  on it - so the runtime offered no elliptic-curve suites, GitHub accepts nothing else, and the TLS
  handshake was refused before any request was sent. GitHub was reachable throughout; the two could
  not agree on encryption
  * Reproduced by removing the module on JDK 17 and 21.0.12 and confirmed absent on a full JDK,
    which is why this was not seen while the feature was being written - it was only ever exercised
    on a development JDK, never on the runtime that is actually shipped
  * Added to all four installer builds, so macOS, Linux, RPM and Windows images can each speak TLS
  * Anything else the installers do over HTTPS was affected the same way, not only the update check
* A failure now says *which* failure it was. Everything was reported as being unable to reach
  GitHub, which was wrong for the one that actually happened - someone told that checks a network
  that is working. A refused handshake, an unresolvable host and a timeout are told apart, and the
  handshake case says in as many words that it is not a network problem
* The workflows run on Node 24. GitHub has deprecated the Node 20 action runtime and warns on every
  run; the actions in use publish Node 24 majors, so each was moved to one

### 1.35.0  (20260812)
* Added **Help > Check for Updates**, so a macOS or Linux copy can find out that a newer one exists
  * Windows has the Microsoft Store for this; macOS and Linux are installed from files people
    download, and nothing told them
  * **Nothing checks on its own.** No outbound call is made unless the menu item is chosen, so
    startup is untouched - offline, behind a proxy, or with GitHub down, the application starts
    exactly as before - and whether to talk to GitHub stays the user's choice
  * It reads the redirect rather than the API: `api.github.com` allows 60 unauthenticated requests
    an hour *per address*, and an institute behind one NAT is one address, while
    `github.com/.../releases/latest` answers 302 to the tag's page and is not limited that way. It
    also excludes pre-releases, which fits how this project releases - the workflow publishes as a
    pre-release until someone marks it Latest, so no one is pointed at a release whose installers
    are not built yet
  * Where it sends people depends on where their builds are: **Windows** the Microsoft Store (the
    releases carry no Windows installer at all), **macOS**
    [glycanbuilder.glyconavi.org](https://glycanbuilder.glyconavi.org/en#download), **Linux** the
    release's own assets, and anything else - a jar run directly, a build from source - the releases
    page
  * Versions are compared part by numeric part. As text "1.34.10" sorts before "1.34.9", so a text
    comparison would stop reporting updates the moment a version reached double digits, quietly and
    only then. What cannot be compared is not announced, and a check that could not reach GitHub
    says so rather than reporting that the application is up to date
  * Measured against the live service: 476 ms to answer, 136 ms to fail and say why with the network
    blocked
* **The About window showed the wrong icon.** It carried the 2021 "GB2" wordmark while the dock, the
  installers and the Store showed the current one - two files that had drifted since the icons were
  replaced. It references `icons/icon_large.png` now rather than carrying a copy: that is the file
  jpackage builds every installer's icon from, so replacing it replaces this too
* **The About window's links did nothing when clicked.** A `JEditorPane` reports a click and leaves
  following it to whoever is listening, and nothing was: `addHyperlinkListener` is called nowhere in
  this application. They open now, through the same code the update check uses - including its
  fallback of showing the address where the desktop cannot open a browser
* The paper is cited by its DOI, [10.1016/j.carres.2017.04.015](https://doi.org/10.1016/j.carres.2017.04.015),
  rather than by a publisher URL - the identifier the article keeps wherever it is hosted. Confirmed
  against CrossRef to be the same article: it resolves to the PII the direct link named

### 1.34.3  (20260812)
* Took the derivatization off a composition's implicit bonds, so a derivatized composition weighs
  what the same glycan written with its linkages weighs (#165)
  * A glycosidic bond consumes a hydroxyl that would otherwise carry a derivatization group. The
    bracket's composition branch took the **water** off for the N-1 implicit bonds; nothing took the
    matching derivatization off, and the members - attached to the bracket rather than to one
    another - were derivatized as though they were free
  * Underivatized the two routes had agreed since 1.34.1, which is why this went unseen.
    Permethylated, Hex3HexNAc2 read **1190.6408** against **1148.5938**, three CH2 too many;
    peracetylated, 1666.5179 against 1540.4863. Permethylation is the ordinary preparation in MS
    glycomics, so this was the common case rather than a corner
  * Measured for N = 2..7, straight and branched alike: the excess is N-2 groups, one fewer than the
    N-1 whose water is subtracted - the remaining one is already accounted for, the root of a
    composition returning before it adds its own adjustment
  * That the linked figure is the right one is checkable independently: permethylated Man3GlcNAc2 as
    [M+Na]+ is 1171.58 in the literature and 1171.5836 here, and adding one Hex must add exactly one
    permethylated Hex residue, 204.0998 - which the linked series does and the composition series did
    not, stepping by 218.1154. The test asserts the increment, so it holds without a remembered total
  * Verified across every combination the mass options offer, composition against linked, all
    agreeing to 1e-6: six derivatizations, seven ion adducts at one to three charges, four neutral
    exchanges, and those crossed with each other

### 1.34.2  (20260812)
* Wrote a composition's GWS so it can be read back (#162)
  * A composition imported from WURCS wrote `--?no glycosidic linkages` where a linkage belongs -
    the marker it carries to say that no linkages are known, written out as though it were a child.
    The parser reads everything after `--?` as a linkage, met a sentence and stopped with
    *invalid format for linkage: " glycosidic linkages"*, so a composition could not be moved
    between the two formats the application itself uses
  * The marker is left out of what is written, as it is left out of the drawing and of the mass.
    The parenthesis count follows the children actually written rather than how many the residue
    has, which stops being the same number once one is skipped
  * Measured: a composition's GWS no longer carries the marker, parses back, and weighs the same
    on the way back - 910.3278 for Hex3HexNAc2
* Gave the marker a name of its own: `Residue#isCompositionMarker()`, with the description it
  matches as `Residue.NO_GLYCOSIDIC_LINKAGES`
  * The same string comparison had grown separately in the renderers (eight places) and the mass
    calculation, and **each place that had not grown one was a fault** - the mass read a water and
    a derivatization group light (1.34.1), and the writer could not be read back (this release).
    All ten places now ask the residue

### 1.34.1  (20260812)
* Stopped weighing a marker that is not a residue, so a composition read from WURCS weighs what
  the composition dialog says it does
  * `WURCSSequence2ToGlycan` hangs a synthetic "no glycosidic linkages" marker off a composition's
    bracket to record that no linkages are known. The renderers have always skipped it -
    `AbstractGlycanRenderer` tests for that description in four places - but `computeMass` had not
    been told about it, and counted it twice
  * Once among the bracket's members, where N members imply N-1 glycosidic bonds: six were assumed
    where there are five, and one water too many came off. Measured, `childrenLinkages.size()` is 6
    for Hex3HexNAc2
  * Once as an ordinary residue, where it collected `(noSubstitutions - no_bonds) *
    substitutionMass` for its single bond to the bracket - nothing underivatized, a whole methyl or
    acetyl group otherwise, which is why the shortfall grew with derivatization
  * Hex3HexNAc2 read **892.3172** where the composition dialog reads **910.3278**, the Man3GlcNAc2
    figure. The two routes now agree to 1e-6 underivatized, permethylated, peracetylated and
    per-deuteromethylated
  * The arithmetic the 1.33.0 composition fix intended is unchanged: sum the members, take off N-1
    waters for the bonds they imply. Only the counting is corrected
  * Found while writing a mass-spectrometry example against glycanbuilder2web's MCP interface,
    where WURCS is the only way a caller can express a composition (#160)
* Wrote the release process down in the README, where the next person will look (#159)

### 1.34.0  (20260810)
* Gave an antenna one parent when reading WURCS, so it is no longer drawn outside its own
  picture (#71)
  * An antenna names the residues it may hang from and is drawn from the bracket; G42735RP names
    three and the reader, having no way to choose, linked the residue to the first and then made
    it a child of the bracket as well - two parents at once, which no tree can hold
  * Everything that walks the structure then met it twice: the renderer laid the sialic acid out
    under the bracket and translated it a second time along with the other parent's subtree,
    leaving it outside the box the renderer had reported and cut off by the edge of the image
  * The writers said it twice too - G42735RP went in as 7,13,12 and came back out of WURCS as
    8,14,13+, with a NeuAc carrying its N-acetyl twice
  * Measured on the 107 WURCS strings in the test sources: only G42735RP differs
* Read an antenna written the other way round by role (#150)
  * WURCS writes the two sides of a linkage in whichever order puts the residue linking through
    its anomeric carbon on the donor side; G42735RP says m1-f?|i?|k?, position 1 on a residue
    whose anomeric carbon is 2, and is parsed the other way round
  * Read as though the sides meant the usual thing, the antenna's own 1 was taken for the
    position on each candidate: the structure was drawn as 1-linked to its galactoses and written
    back as m2-f1|i1|k1, stating a definite position where the sequence said it was unknown
  * The same reading left a candidate residue with two parents, dropping it from the structure,
    and could hand LinkageConnector a null acceptor - G00955WX written that way did not import
  * G42735RP now draws byte for byte the picture its well-formed twin draws
* Drew a composition whether or not the reducing-end marker is shown (#153)
  * A composition has no residue privileged as the reducing end, and the renderer laid it out
    from the residue past that marker - nothing at all - so asking for one without the marker
    gave a blank 1x1 image, or a NullPointerException from the legend measuring a box that had
    never been computed
  * Whether the marker is drawn is a display preference; whether the composition is drawn no
    longer follows it
* Moved batik to 1.19 and fop to 2.11, together (#144)
  * batik 1.9 carries the SSRF and remote-class-loading run fixed later in the 1.x line -
    CVE-2019-17566, CVE-2020-11987 and the 2022 group including CVE-2022-44729 - and both
    libraries travel to every consumer
  * They cannot move apart: fop is built against one batik family and mixing them fails at
    runtime rather than at build time, so the pair comes from fop-parent's own batik.version
  * Verified past the test suite: the desktop application starts on the new pair, and
    glycanbuilder2web builds, runs and exports every format the library offers - PDF, PS, EPS,
    PNG, JPG, BMP, SVG
* Declared each plugin once, and each version
  * maven-deploy-plugin was declared twice and exec-maven-plugin had no version, both of which
    Maven warned about on every build, the first adding that future versions might no longer
    accept such a build; jdom was asked for by its pre-relocation coordinates
  * The effective pom and the resolved dependency list are unchanged - the build simply stopped
    warning
### 1.33.0  (20260810)
* Wrote the configuration where the user may write, so the application starts on Windows (#10)
  * A first run saved it to the path it had just tried to read it from - normally the bundled
    resource "/config.xml" - so the write went to whatever that name resolves to on disk: the
    working directory of whatever launched the application, which from the Windows start menu is
    C:\WINDOWS\system32, where it is denied and nothing starts
  * It saves to the per-user location the workspace already knew about, creating the directory
  * Opening a configuration that is neither a file nor a resource now answers no, instead of
    falling back to src/main/resources/config.xml - a build-tree path absent from every
    distributed jar, so the fallback could only ever throw on a first run
* Gave a glycosidic bond its linkage types, on every route in (#4)
  * The pass that works them out had no branch for an ordinary sugar-sugar bond at all, only for
    substituents and bridges, so every glycosidic linkage stayed UNVALIDATED: the donor gives up
    the OH at its anomeric centre (DEOXY), the acceptor keeps the oxygen (H_AT_OH)
  * And it ran in one place, the WURCS writer, so a structure carried placeholders until the
    moment it was written back - all three readers run it now, and GWS, WURCS and GlycoCT agree
  * Nothing written out changes: seven structures were exported to all three formats before and
    after, byte-identical, which is what stating a type in the model had to agree with
* Kept an antenna's parents when reading GlycoCT, so a glycan is drawn the same whichever
  sequence it arrived as (#62)
  * GlycoCT states them in the UND section's ParentIDs and the reader dropped them, so an antenna
    knew of no parents; the renderer asks exactly that when it decides whether to draw a link
    towards the bracket, and G00955WX came out with the link from WURCS and without it from
    GlycoCT
  * Measured on G00955WX: eleven parents on both routes now, and the two SVGs identical
* Said what has to be true of any layout, before changing one (groundwork for #58 and #71)
  * Every residue lies within the bounding box the renderer reports, and no two share a spot -
    properties that hold whatever the layout looks like, so an improvement passes them and a
    mistake does not, where a frozen SVG would fail on both
  * Nine structures hold them; G42735RP of #71 does not, and its test says so, failing the day
    #71 is fixed
### 1.32.0  (20260809)
* Wrote structures with bridges to GlycoCT, which had exported as an empty string
  * The bridge went to the namescheme converter decorated like a sugar - "?-P", which nothing
    could resolve - and undecorated it resolved to a substituent whose exchange table only knows
    the single-attachment form
  * Bridges are now typed substituent nodes in GlycoCT's own vocabulary, both attachments at 1,
    and the sugar's side of each bond typed by the atom the bridge attaches through - oxygen
    keeps the sugar's OH (o), nitrogen and sulfur replace it (d)
  * P, S, SH, N, Suc and PyrP round-trip through the GlycoCT reader; NS, PEtn and PPEtn attach
    through two different atoms whose sides the model does not record, so they still refuse
    rather than guess
* Refused a cyclic structure graph with a sentence, not a StackOverflowError
  * A WURCS with two connections between the same residues - G11127BT's bridge plus a direct
    bond - became a genuine cycle, and the first tree walk to touch it descended forever
  * The importer refuses the cycle before the document sees it, and the GWS writer guards
    itself against any cyclic graph arriving another way
* Failed in WURCS terms, not in Java's
  * A conversion failure was a raw NullPointerException or StringIndexOutOfBounds, naming
    nothing; it is now a WURCSToGlycanException saying what failed on which sequence, with the
    original chained underneath - failures that already speak pass through untouched
  * Fourteen printStackTrace calls in the conversion and model classes go through LogUtils now,
    so they answer to the logging configuration
* Moved FOP off CVE-2017-5661 (an XXE in its readers) to 2.2, with the batik 1.9 family it was
  built against - bumping fop alone fails at runtime on the first PDF export, so PDF, PS and EPS
  are now each transcoded in a test and checked for the magic bytes of the format they claim to be
### 1.31.0  (20260809)
* Read the alditol back from the reducing end's type when loading GWS
  * Every .gws file saved before 1.30.0 records a reduced end with the ring letter still "p", and
    loading one turned the alditol into a ring again: the WURCS reverted from h2122h to a cyclic
    residue, two hydrogens lighter, with nothing said
  * The rule is setReducingEndType's own, applied on the way in; files that already say "o", free
    reducing ends and structures with no sugar under the root are left exactly as they are
* Gave the generic deoxy-HexNAc its missing oxygen
  * The dictionary said C8H15NO4 where the deoxy form of HexNAc is C8H15NO5, so the generic weighed
    189.1001 against FucNAc, RhaNAc and QuiNAc at 205.0950 - one oxygen, subtracted twice
  * A structure drawn with the generic was quietly 15.9949 lighter than the same structure drawn
    with any specific residue it stands for
* Attached a substituent's side of its bond at 1 in GlycoCT
  * The exporter wrote whatever the bond recorded, which for the GAG templates was unknown, so
    gagheparin exported lines like 1:1d(2+-1)2n and GlyTouCan's graphic search rejected the
    structure: "for this substituent sulfate linkage pos must be 1"
  * Substituents only, and only where the bond says unknown - a sugar's attachment really can be
    unknown, and every core template is now held by test to export no "-1" substituent attachment
### 1.30.0  (20260808)
* Wrote a labelled reducing end as itself, where every label wrote what a free reducing end wrote
  * PA, 2AB, AA and the other eight are reductive aminations, so each leaves its sugar acyclic -
    only the alditol marker was recorded as doing so
  * A 2AB glycan weighed 120 Da more than a free one and produced the same WURCS, so two
    structures registered as one
  * Which reducing ends reduce is asked of the residue type rather than listed
* Kept the ring form and the alditol and aldehyde flags saying one thing
  * Setting the ring form now sets the flags the exporters actually read, so a caller that is not
    the desktop canvas no longer leaves a residue that says it is acyclic and writes as a ring
  * A saved alditol came back a ring, and undo, which goes through GWS, quietly un-reduced
    whatever it touched
* Stored the open-chain form in GWS, which its ring codes did not include
  * A structure drawn as an open chain could be saved and then not opened
* Drew a labelled reducing end on an acyclic sugar
  * An acyclic sugar suppressed the reducing-end symbol whatever it was, which hid every label
    once labels were correctly recorded as making their sugar acyclic
  * A plain alditol still draws none: the sugar's own marker says it
* Fixed Ctrl+Left navigating down, which it has done since the first commit
* Fixed cloning a structure built through the API rather than parsed
  * It has no bracket, which the clone reached through regardless - taking computeMass(String)
    with it, since that clones before changing the isotope

### 1.29.0  (20260808)
* Wrote eleven residues that no WURCS string could be produced for
  * Kdo, Mur, MurNAc, MurNGc, Bac, Dha, Api, and both manno-heptoses
  * Residues that could not be written now say which residue and why, instead of failing silently
  * dHexA is still refused: its definition records no carbon for the deoxy the name claims
* Added TalA, the one hexuronate SNFG names that had a symbol here but no residue
* Wrote monovalent pyruvate, using the MAP the WURCS 2.0 specification defines for it
* Changed the default configuration of Lyx from L to D
  * SNFG and PubChem both give the symbol as D-Lyxose, and the symbol drawn for it already meant D
  * A structure saved before this keeps its meaning: GWS records the configuration explicitly
* Corrected Dha, which had no anomeric carbon, configuration or ring recorded, and Api, which was
  recorded as a pyranose where it is the one furanose SNFG makes an exception of
* Read WURCS through this project's own dictionaries rather than a converter's tables
  * A residue is now recognised in every form it is written in, not only with a ring - an
    undetermined anomeric carbon, an alditol and an open chain were all going unrecognised
  * A residue drawn in the configuration that is not its default is read back as itself
  * Substituents on a residue written without a ring are no longer lost
* Fixed the legend under a residue drawn without a symbol overwriting its residue type
  * Reading one structure changed what another said, and the type's own description - the one the
    menus show - was replaced for the rest of the session
* Fixed the application failing to start on Linux distributions that no longer ship GTK2
* Removed the DJNativeSwing and SWT dependencies, which the application never used
  * The native interface was opened and pumped without any native component being created
  * Opening it forked a second JVM and pulled in a platform SWT build and its matching GTK
* Removed the platform SWT profiles that existed only to supply those dependencies
* Stopped passing -XstartOnFirstThread on macOS, which SWT needed and Swing cannot start under
  * The macOS installer built an app that opened no window

### 1.28.0  (20260807)
* Fixed bridge substituents within one monosaccharide disappearing from WURCS export
  * 4,6-pyruvate, anhydro, and "Both" type bridges used within a single residue
  * An ether bridge is written as its linkage positions alone, without "*O*"
* Fixed (S)/(R)/(X)-pyruvate collapsing to the same stereo notation on WURCS export
* Held substituent and bridge MAP codes in residue_types and cross_linked_substituent_types
  as an optional last column
* Normalized MAP codes on WURCS export, accepting either spelling on import
* Removed the GlyContainer conversion path, which the WURCS parser no longer used
* Fixed Mur and MurNGc molecular compositions
* Added warning when WURCS Composition is exported

### 1.27.0  (20260806)
* Updated README.md to add installer info
* Fixed error when root is alditol or open-chain
* Fixed onBorder check not to have linkage to substituent with placement
* Restored feature to remember last directory and recent files
* Trimmed spaces on the head of description
* Set empty icons on GAGs in Add structure
* Fixed composition representation
* Updated sentences for remembering recent files
* Fixed image for rotation button icon
* Removed action and function for root of fragment and composition
* Fixed to show linkage when terminals are added to bracket
* Changed not to rotate substituent
* Organized substituents and their categories
  * O-type,N-type,Organic,Inorganic -> O-type,N-type,Deoxy-type,P/S-type
  * Removed unused substituents and "unknown"
* Updated handling for bridge substituents
* Updated WURCS conversion for substitutents
* Removed Modification category
* Fixed other reducing end input
* Updated collision check for linkage positions

### 1.26.1  (20260728)
* Fixed anomeric symbol representation when aglycon is hidden
* Fixed not to rotate symbol
* Updated SVG export to match to other image export

### 1.26.0  (20260708)
* Added methyl-phosphate (PMe) as a new organic substituent
* Handled multi-line and selected WURCS export
* Set file extension to “gws” when saving
* Handled open-chain (aldehyde/keto) form
* Updated read process from GWS to handle parents of fragment and bridging substituent
* Updated lib: glycanformatconverter 2.10.5
* Update lib: wurcsframework 1.3.3

### 1.25.6  (20260205)
* Removed incorrect template structures

### 1.25.5  (20251125)
* Updated dependency location for artifacts in org.glycoinfo.eurocarbdb.depends

### 1.25.4  (20241008)
* Fixed wrong MAP encoding for O-linked substituents

### 1.25.3  (20240826)
* Update lib: glycanformatconverter 2.10.4

### 1.25.2  (20240520)
* Fixing the High Mannose Structure Template
* Update lib: wurcsframework 1.3.1
* Update lib: glycanformatconverter 2.10.3

### 1.25.1  (20240321)
* Update pom.xml: Add dependency of org.eclipse.swt.cocoa.macosx.aarch64
* Update lib: WURCSFramework 1.2.15

### 1.25.0  (20231031)
* changed not to export to WURCS from Composition structure.

### 1.24.0 (20230915)
* Update lib: WURCSFramework 1.2.14

### 1.23.1 (20230628)
* typo in about_builder.html. version 1.23.0-SNAPSHOT to 1.23.1

### 1.23.0 (20230628)
* Update lib: glycanformatconverter 2.9.1
* Update lib: MolecularFramework 1.0.0
* Update lib: wurcsframework 1.2.13

### 1.22.0 (20230113)
* Update lib: glycanformatconverter 2.8.2

### 1.21.0 (20230113)
* Fixed URL (https:/nexus.glycoinfo.org/content/groups/public).
* Update lib: glycanformatconverter 2.8.0
* Update lib: wurcsframework 1.2.9

### 1.20.1 (20221228)
* Changed the dependency of logger from log4j to log4j-over-slf4j.

### 1.20.0 (20221118)
* Fix a stack overflow error when drawing glycan had repeat units.

### 1.19.0 (20220829)
* Blue RGB value of the SNFG was changed `0,144,188` to `0,114,188`.
* A clearance of bracket for glycan fragments was modified. 

### 1.18.1 (20220419)
* Change register API url `https://api.gtc.beta.glycosmos.org/glycan/register` to `https://api.beta.glytoucan.org/glycan/register`

### 1.18.0 (20220418)
* Change API url `https://gtc.beta.glycosmos.org/` to `https://beta.glytoucan.org/`

### 1.17.1 (20220325)
* Change anomeric state of the reducing end of Glc3Man9GlcNAc2 (α -> β) 

### 1.17.0 (20220208)
* Add "Write" function (for GlycoWorkbench)
* Change usable undo count 50 from 20
* Change configuration of N-glycan high mannose (Man6 -> Man9)

### 1.16.0 (20220204)
* Implemented function and user-interface of GlyTouCan registration for GlycoWorkbench
  * Send Structure Data
  * GlyTouCanID List
  * Change User

### 1.15.0 (20220111)
* Bug fix (#30, #35, #36)
* GIC develop phase-2
* Add N-Glycan templates: Complex, Hybrid, Oligosaccharide
* Display an available file format in file select dialog
* Fixed reducing end of O-glycan (core1~8)

### 1.14.0 (20211201)
* Update maven configurations

### 1.13.0 (20210805)
* 


### 1.12.0 ()

### 1.11.0 ()

### 1.10.0 ()

### 1.0.91 ()

### 1.0.9 ()

### 1.0.8 ()

### 1.0.7 ()

### 1.0.6 ()

### 1.0.5-snapshot ()

### 1.0.4-snapshot ()
