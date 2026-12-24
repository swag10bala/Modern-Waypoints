package com.waypoints.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.File;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

/** Small helpers to read and write the mod's JSON files safely (UTF-8, atomic writes). */
public final class JsonFiles {
   public static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Charset UTF_8 = Charset.forName("UTF-8");

   private JsonFiles() {
   }

   /** Returns null when the file does not exist or cannot be parsed. */
   public static <T> T read(File file, Type type) {
      if (!file.isFile()) {
         return null;
      }

      try {
         return GSON.fromJson(decode(Files.readAllBytes(file.toPath())), type);
      } catch (Exception e) {
         Log.error("Could not read " + file.getName(), e);
         return null;
      }
   }

   /** Writes to a temporary file first, so a crash mid-write never corrupts the real file. */
   public static void write(File file, Object value, Type type) {
      try {
         File dir = file.getParentFile();
         if (dir != null && !dir.exists()) {
            dir.mkdirs();
         }

         File temp = new File(dir, file.getName() + ".tmp");
         Files.write(temp.toPath(), GSON.toJson(value, type).getBytes(UTF_8));
         Files.move(temp.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING);
      } catch (IOException e) {
         Log.error("Could not save " + file.getName(), e);
      }
   }

   /** Older versions saved with the system charset; accept both so accented names survive. */
   private static String decode(byte[] bytes) {
      try {
         return UTF_8.newDecoder()
            .onMalformedInput(CodingErrorAction.REPORT)
            .onUnmappableCharacter(CodingErrorAction.REPORT)
            .decode(ByteBuffer.wrap(bytes))
            .toString();
      } catch (CharacterCodingException e) {
         return new String(bytes, Charset.defaultCharset());
      }
   }
}
