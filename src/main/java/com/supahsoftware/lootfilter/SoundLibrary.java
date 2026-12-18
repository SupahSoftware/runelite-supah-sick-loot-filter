package com.supahsoftware.lootfilter;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.concurrent.ScheduledExecutorService;
import java.util.function.Consumer;
import javax.inject.Inject;
import javax.inject.Singleton;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import net.runelite.client.audio.AudioPlayer;
import net.runelite.client.util.Filepath;

/**
 * The drop sounds players picked. Plugins can't go back to a file elsewhere on the computer after
 * a restart, so picking one copies it into the plugin's own folder and styles keep just its name.
 */
@Slf4j
@Singleton
class SoundLibrary
{
	/** About a minute of CD quality sound. Each one is loaded whole when it plays. */
	static final long MAX_BYTES = 10 * 1024 * 1024;
	/** The quietest the sound system goes. */
	private static final float SILENT_DB = -80f;

	private final AudioPlayer audioPlayer;
	private final ScheduledExecutorService executor;
	private final SupahSickLootFilterConfig config;
	private volatile Filepath folder;

	/** Why a file can't be used, worded for the player. */
	static class SoundException extends Exception
	{
		SoundException(String message)
		{
			super(message);
		}
	}

	@Inject
	SoundLibrary(AudioPlayer audioPlayer, ScheduledExecutorService executor, SupahSickLootFilterConfig config)
	{
		this.audioPlayer = audioPlayer;
		this.executor = executor;
		this.config = config;
	}

	void setFolder(Filepath folder)
	{
		this.folder = folder;
	}

	/** Whether the sound is there to play. It won't be after importing someone else's filter. */
	boolean has(String name)
	{
		try
		{
			return folder.joinSegment(name).isFile();
		}
		catch (IllegalArgumentException e)
		{
			return false;
		}
	}

	/** Plays a sound in the background. Does nothing if it's missing. */
	void play(String name)
	{
		if (config.dropSoundVolume() <= 0 || !has(name))
		{
			return;
		}
		executor.execute(() ->
		{
			try
			{
				audioPlayer.play(folder.joinSegment(name), gain(config.dropSoundVolume()));
			}
			catch (Exception e)
			{
				log.warn("Unable to play drop sound {}", name, e);
			}
		});
	}

	/**
	 * Adds a file in the background, playing it once to prove it works. Calls back on the Swing
	 * thread with either the sound's name or what went wrong.
	 */
	void add(Filepath source, Consumer<String> onAdded, Consumer<String> onError)
	{
		executor.execute(() ->
		{
			try
			{
				String name = add(source);
				SwingUtilities.invokeLater(() -> onAdded.accept(name));
			}
			catch (SoundException e)
			{
				SwingUtilities.invokeLater(() -> onError.accept(e.getMessage()));
			}
		});
	}

	String add(Filepath source) throws SoundException
	{
		try
		{
			if (source.size() > MAX_BYTES)
			{
				throw new SoundException("That file is too big. Drop sounds can be up to 10 MB.");
			}
			byte[] sound = read(source);
			audioPlayer.play(new ByteArrayInputStream(sound), gain(config.dropSoundVolume()));
			return store(source.getFileName(), sound);
		}
		catch (UnsupportedAudioFileException | IllegalArgumentException e)
		{
			log.debug("Unsupported drop sound {}", source, e);
			throw new SoundException("That file can't be played. RuneLite only plays WAV files, so convert "
				+ "MP3s to WAV (16-bit PCM) first.");
		}
		catch (LineUnavailableException e)
		{
			log.debug("No line for drop sound {}", source, e);
			throw new SoundException("Your sound device couldn't play that file. Try a 16-bit PCM WAV.");
		}
		catch (IOException e)
		{
			log.warn("Unable to add drop sound {}", source, e);
			throw new SoundException("That file couldn't be copied. Check that it still exists and try again.");
		}
	}

	/**
	 * Saves a sound under its own name, or a numbered one if a different sound already has it.
	 */
	private String store(String fileName, byte[] sound) throws IOException
	{
		folder.createDirectories();
		String safeName = safeName(fileName);
		for (int copy = 1; ; copy++)
		{
			String name = numbered(safeName, copy);
			Filepath target = folder.joinSegment(name);
			if (!target.exists())
			{
				target.write(sound);
				return name;
			}
			if (target.isFile() && target.size() == sound.length && Arrays.equals(read(target), sound))
			{
				return name;
			}
		}
	}

	private static byte[] read(Filepath file) throws IOException
	{
		try (InputStream in = file.openInputStream())
		{
			return in.readAllBytes();
		}
	}

	/** Swaps out characters RuneLite doesn't allow in file names, which some systems do. */
	static String safeName(String fileName)
	{
		return fileName.replaceAll("[\\x00-\\x1f<>:\"/\\\\|?*~]", "_");
	}

	/** "drop.wav", "drop (2).wav", "drop (3).wav"... */
	static String numbered(String fileName, int copy)
	{
		if (copy <= 1)
		{
			return fileName;
		}
		int dot = fileName.lastIndexOf('.');
		int end = dot > 0 ? dot : fileName.length();
		return fileName.substring(0, end) + " (" + copy + ")" + fileName.substring(end);
	}

	/** A volume percentage in decibels, the way the sound system wants it. */
	static float gain(int volumePercent)
	{
		if (volumePercent <= 0)
		{
			return SILENT_DB;
		}
		return Math.max(SILENT_DB, (float) (20 * Math.log10(Math.min(volumePercent, 100) / 100.0)));
	}
}
