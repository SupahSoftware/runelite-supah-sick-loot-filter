package com.supahsoftware.lootfilter;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.sound.sampled.UnsupportedAudioFileException;
import net.runelite.client.audio.AudioPlayer;
import net.runelite.client.util.Filepath;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

public class SoundLibraryTest
{
	@Rule
	public final TemporaryFolder temp = new TemporaryFolder();

	private Path library;
	private boolean playable = true;
	private SoundLibrary sounds;

	@Before
	public void setUp()
	{
		AudioPlayer silent = new AudioPlayer()
		{
			@Override
			public void play(InputStream stream, float gain) throws UnsupportedAudioFileException
			{
				if (!playable)
				{
					throw new UnsupportedAudioFileException();
				}
			}
		};
		library = temp.getRoot().toPath().resolve("library");
		sounds = new SoundLibrary(silent, null, new SupahSickLootFilterConfig()
		{
		});
		sounds.setFolder(Filepath.Unchecked.getRooted(library));
	}

	private Filepath file(String folder, String name, byte... content) throws IOException
	{
		Path path = temp.getRoot().toPath().resolve(folder).resolve(name);
		Files.createDirectories(path.getParent());
		Files.write(path, content);
		return Filepath.Unchecked.getRooted(path);
	}

	private String addError(Filepath source)
	{
		try
		{
			sounds.add(source);
		}
		catch (SoundLibrary.SoundException e)
		{
			return e.getMessage();
		}
		fail("expected the file to be refused");
		return null;
	}

	@Test
	public void addingCopiesTheFile() throws Exception
	{
		assertFalse(sounds.has("drop.wav"));
		assertEquals("drop.wav", sounds.add(file("music", "drop.wav", (byte) 1, (byte) 2)));
		assertTrue(sounds.has("drop.wav"));
		assertArrayEquals(new byte[]{1, 2}, Files.readAllBytes(library.resolve("drop.wav")));
	}

	@Test
	public void aDifferentSoundWithATakenNameGetsANumber() throws Exception
	{
		sounds.add(file("a", "drop.wav", (byte) 1));
		assertEquals("drop (2).wav", sounds.add(file("b", "drop.wav", (byte) 2)));
		assertEquals("drop.wav", sounds.add(file("c", "drop.wav", (byte) 1)));
		assertEquals("drop (2).wav", sounds.add(file("d", "drop.wav", (byte) 2)));
		assertArrayEquals(new byte[]{1}, Files.readAllBytes(library.resolve("drop.wav")));
	}

	@Test
	public void unplayableFilesAreRefusedAndNotCopied() throws Exception
	{
		playable = false;
		assertTrue(addError(file("music", "drop.mp3", (byte) 1)).contains("WAV"));
		assertFalse(sounds.has("drop.mp3"));
	}

	@Test
	public void missingAndHugeFilesAreRefused() throws Exception
	{
		assertTrue(addError(Filepath.Unchecked.getRooted(temp.getRoot().toPath().resolve("gone.wav"))).contains("copied"));
		assertTrue(addError(file("music", "long.wav", new byte[(int) SoundLibrary.MAX_BYTES + 1])).contains("too big"));
	}

	@Test
	public void namesFromSharedFiltersCantLeaveTheFolder() throws Exception
	{
		file("", "secret.wav", (byte) 1);
		assertFalse(sounds.has("../secret.wav"));
		assertFalse(sounds.has(""));
	}

	@Test
	public void namesAreMadeSafeAndNumbered()
	{
		assertEquals("a_b_.wav", SoundLibrary.safeName("a:b?.wav"));
		assertEquals("drop.wav", SoundLibrary.numbered("drop.wav", 1));
		assertEquals("my.drop (3).wav", SoundLibrary.numbered("my.drop.wav", 3));
		assertEquals("drop (2)", SoundLibrary.numbered("drop", 2));
	}

	@Test
	public void volumeBecomesDecibels()
	{
		assertEquals(0f, SoundLibrary.gain(100), 0.001f);
		assertEquals(-6.02f, SoundLibrary.gain(50), 0.01f);
		assertEquals(-80f, SoundLibrary.gain(0), 0f);
		assertEquals(0f, SoundLibrary.gain(500), 0.001f);
	}
}
