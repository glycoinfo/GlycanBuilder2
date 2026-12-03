package org.glycoinfo.WURCSFramework.Glycan;

import static org.junit.Assert.assertEquals;
import static org.junit.Assume.assumeFalse;

import java.awt.GraphicsEnvironment;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import javax.swing.JSpinner;
import javax.swing.SwingUtilities;

import org.eurocarbdb.application.glycanbuilder.BuilderWorkspace;
import org.eurocarbdb.application.glycanbuilder.massutil.CompositionOptions;
import org.eurocarbdb.application.glycanbuilder.massutil.IonCloud;
import org.eurocarbdb.application.glycanbuilder.massutil.MassOptions;
import org.eurocarbdb.application.glycanbuilder.renderutil.GlycanRendererAWT;
import org.eurocarbdb.application.glycanbuilder.util.CompositionDialog;
import org.glycoinfo.application.glycanbuilder.converterWURCS2.WURCS2Parser;
import org.junit.BeforeClass;
import org.junit.Test;

/**
 * The composition dialog offers the substituents a composition counts on its own - sulfate,
 * phosphate, methyl-phosphate and O-acetyl (#412) - and what is typed there is what is written.
 *
 * <p>The dialog's substituent fields had been commented out, so none of the four could be counted
 * from it. A dialog needs a display, so this is skipped where there is none, as on CI.
 */
public class CompositionDialogOffersSubstituentsTest {

	@BeforeClass
	public static void loadDictionaries() {
		new BuilderWorkspace(new GlycanRendererAWT()).setAutoSave(false);
	}

	/** Hex 2, PMe 1 and S 1 typed in the dialog reach the counts, and write what glycompconverter 1.1.1 writes for "Hex:2|PMe:1|S:1". */
	@Test
	public void whatIsTypedIsCountedAndWritten() throws Exception {
		assumeFalse("a dialog needs a display", GraphicsEnvironment.isHeadless());

		final CompositionOptions counts = new CompositionOptions();
		final Exception[] failed = new Exception[1];
		SwingUtilities.invokeAndWait(() -> {
			try {
				CompositionDialog dialog = new CompositionDialog(null, counts);
				try {
					spinner(dialog, "field_hex").setValue(2);
					spinner(dialog, "field_pme").setValue(1);
					spinner(dialog, "field_s").setValue(1);
					Method retrieve = CompositionDialog.class.getDeclaredMethod("retrieveData");
					retrieve.setAccessible(true);
					retrieve.invoke(dialog);
				} finally {
					dialog.dispose();
				}
			} catch (Exception e) {
				failed[0] = e;
			}
		});
		if (failed[0] != null) throw failed[0];

		assertEquals(2, counts.HEX);
		assertEquals(1, counts.PME);
		assertEquals(1, counts.S);
		assertEquals(0, counts.P);
		assertEquals(0, counts.AC);

		MassOptions neutral = new MassOptions();
		neutral.DERIVATIZATION = MassOptions.NO_DERIVATIZATION;
		neutral.ION_CLOUD = new IonCloud();
		assertEquals("WURCS=2.0/1,2,3/[axxxxh-1x_1-5]/1-1/"
				+ "a?|b?}*OPOC/3O/3=O_a?|b?}*OSO/3=O/3=O_a?|b?}-{a?|b?",
				new WURCS2Parser().toWURCS(counts.getCompositionAsGlycan(neutral)));
	}

	private static JSpinner spinner(CompositionDialog dialog, String name) throws Exception {
		Field field = CompositionDialog.class.getDeclaredField(name);
		field.setAccessible(true);
		return (JSpinner) field.get(dialog);
	}
}
