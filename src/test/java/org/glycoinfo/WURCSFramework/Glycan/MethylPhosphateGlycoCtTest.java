package org.glycoinfo.WURCSFramework.Glycan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.eurocarbdb.application.glycanbuilder.BuilderWorkspace;
import org.eurocarbdb.application.glycanbuilder.Glycan;
import org.eurocarbdb.application.glycanbuilder.converterGlycoCT.GlycoCTCondensedParser;
import org.eurocarbdb.application.glycanbuilder.massutil.MassOptions;
import org.eurocarbdb.application.glycanbuilder.renderutil.GlycanRendererAWT;
import org.glycoinfo.application.glycanbuilder.converterWURCS2.WURCS2Parser;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * A methyl-phosphate (PMe) is written to GlycoCT and read back from it.
 *
 * <p>The dictionary has had PMe, and WURCS has carried it, but GlycoCT did not: MolecularFramework
 * 1.0.0 had no such substituent, and ResourcesDB 1.0.0 no template to translate it through. The
 * export came back empty, and {@code methyl-phosphate} in GlycoCT could not be read.
 * MolecularFramework 1.0.1 and ResourcesDB 1.0.1 add both.
 */
public class MethylPhosphateGlycoCtTest {

	private static final String GLC_6_PME = "WURCS=2.0/1,1,0/[a2122h-1b_1-5_6*OPOC/3O/3=O]/1/";

	@BeforeClass
	public static void loadDictionaries() {
		new BuilderWorkspace(new GlycanRendererAWT()).setAutoSave(false);
	}

	private static Glycan fromWurcs(String wurcs) throws Exception {
		return new WURCS2Parser().readGlycan(wurcs, new MassOptions());
	}

	/** Written as a methyl-phosphate on O6. It was written as nothing at all. */
	@Test
	public void itIsWrittenToGlycoCt() throws Exception {
		String glycoct = new GlycoCTCondensedParser(false).writeGlycan(fromWurcs(GLC_6_PME));
		assertTrue(glycoct, glycoct.contains("2s:methyl-phosphate"));
		assertTrue(glycoct, glycoct.contains("1:1o(6+1)2n"));
	}

	/** GlycoCT naming a methyl-phosphate is read as PMe, and writes the WURCS it came from. */
	@Test
	public void itIsReadFromGlycoCt() throws Exception {
		String glycoct = "RES\n1b:b-dglc-HEX-1:5\n2s:methyl-phosphate\nLIN\n1:1o(6+1)2n";
		Glycan read = new GlycoCTCondensedParser(false).readGlycan(glycoct, new MassOptions());
		assertTrue(read.toString(), read.toString().contains("--6?1PMe"));
		assertEquals(GLC_6_PME, new WURCS2Parser().writeGlycan(read));
	}

	/** Out to GlycoCT and back, the structure is the one it was. */
	@Test
	public void itSurvivesARoundTrip() throws Exception {
		GlycoCTCondensedParser glycoct = new GlycoCTCondensedParser(false);
		Glycan back = glycoct.readGlycan(glycoct.writeGlycan(fromWurcs(GLC_6_PME)), new MassOptions());
		assertEquals(GLC_6_PME, new WURCS2Parser().writeGlycan(back));
	}
}
