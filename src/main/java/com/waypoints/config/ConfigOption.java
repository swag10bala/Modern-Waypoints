package com.waypoints.config;

import java.util.function.BiConsumer;
import java.util.function.Function;
import net.minecraft.client.resources.I18n;

/**
 * Describes one setting of {@link ModConfig}: how to read it, write it, clamp it and show it.
 * Instances are declared in {@link ConfigOptions}.
 */
public abstract class ConfigOption {
   public final Section section;
   /** Lang key, e.g. option.waypoints.labelScale. */
   public final String langKey;

   protected ConfigOption(Section section, String id) {
      this.section = section;
      this.langKey = "option.waypoints." + id;
   }

   public String displayName() {
      return I18n.format(this.langKey);
   }

   /** Text shown next to the name, e.g. "1.5" or "On". */
   public abstract String displayValue(ModConfig config);

   /** Copies this setting from one config to another (used when loading and resetting). */
   public abstract void copy(ModConfig from, ModConfig to);

   /** Puts the value back into its valid range. */
   public abstract void sanitize(ModConfig config);

   /** Groups shown as headings in the Settings tab, in this order. */
   public enum Section {
      PLATE("gui.waypoints.section.plate"),
      MENU("gui.waypoints.section.menu");

      public final String langKey;

      Section(String langKey) {
         this.langKey = langKey;
      }
   }

   /** A number edited with a slider. Whole numbers when {@code step} is 1. */
   public static final class Slider extends ConfigOption {
      public final float min;
      public final float max;
      public final float step;
      private final Function<ModConfig, Float> getter;
      private final BiConsumer<ModConfig, Float> setter;

      public Slider(Section section, String id, float min, float max, float step,
                    Function<ModConfig, Float> getter, BiConsumer<ModConfig, Float> setter) {
         super(section, id);
         this.min = min;
         this.max = max;
         this.step = step;
         this.getter = getter;
         this.setter = setter;
      }

      public float get(ModConfig config) {
         return this.getter.apply(config);
      }

      public void set(ModConfig config, float value) {
         float clamped = Math.max(this.min, Math.min(this.max, value));
         if (this.step > 0.0F) {
            clamped = this.min + Math.round((clamped - this.min) / this.step) * this.step;
         }

         this.setter.accept(config, clamped);
      }

      /** Position of the current value between min (0) and max (1). */
      public float getFraction(ModConfig config) {
         return (this.get(config) - this.min) / (this.max - this.min);
      }

      public void setFraction(ModConfig config, float fraction) {
         this.set(config, this.min + fraction * (this.max - this.min));
      }

      @Override
      public String displayValue(ModConfig config) {
         float value = this.get(config);
         return this.step >= 1.0F ? String.valueOf(Math.round(value)) : String.format("%.1f", value);
      }

      @Override
      public void copy(ModConfig from, ModConfig to) {
         this.setter.accept(to, this.getter.apply(from));
      }

      @Override
      public void sanitize(ModConfig config) {
         this.set(config, this.get(config));
      }
   }

   /** An on/off setting shown as a checkbox. */
   public static final class Toggle extends ConfigOption {
      private final Function<ModConfig, Boolean> getter;
      private final BiConsumer<ModConfig, Boolean> setter;

      public Toggle(Section section, String id, Function<ModConfig, Boolean> getter, BiConsumer<ModConfig, Boolean> setter) {
         super(section, id);
         this.getter = getter;
         this.setter = setter;
      }

      public boolean get(ModConfig config) {
         return this.getter.apply(config);
      }

      public void set(ModConfig config, boolean value) {
         this.setter.accept(config, value);
      }

      @Override
      public String displayValue(ModConfig config) {
         return I18n.format(this.get(config) ? "options.on" : "options.off");
      }

      @Override
      public void copy(ModConfig from, ModConfig to) {
         this.setter.accept(to, this.getter.apply(from));
      }

      @Override
      public void sanitize(ModConfig config) {
      }
   }

   /** One value out of an enum, shown as a button that cycles through the values. */
   public static final class Choice<E extends Enum<E>> extends ConfigOption {
      private final E[] values;
      private final Function<ModConfig, E> getter;
      private final BiConsumer<ModConfig, E> setter;

      public Choice(Section section, String id, E[] values, Function<ModConfig, E> getter, BiConsumer<ModConfig, E> setter) {
         super(section, id);
         this.values = values;
         this.getter = getter;
         this.setter = setter;
      }

      public void cycle(ModConfig config, boolean backwards) {
         int index = this.getter.apply(config).ordinal() + (backwards ? -1 : 1);
         this.setter.accept(config, this.values[(index + this.values.length) % this.values.length]);
      }

      /** Lang key per value: option.waypoints.&lt;id&gt;.&lt;value in lower case&gt;. */
      @Override
      public String displayValue(ModConfig config) {
         return I18n.format(this.langKey + "." + this.getter.apply(config).name().toLowerCase());
      }

      @Override
      public void copy(ModConfig from, ModConfig to) {
         this.setter.accept(to, this.getter.apply(from));
      }

      @Override
      public void sanitize(ModConfig config) {
         if (this.getter.apply(config) == null) {
            this.setter.accept(config, this.values[0]);
         }
      }
   }
}
