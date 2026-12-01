package net.donila.friend.talk;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;


import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
public final class Met {
   private final Map<ResourceLocation, Integer> сколько = new LinkedHashMap();
   private final Set<String> сказаноРаз = new HashSet();
   private final Map<ResourceLocation, Set<String>> колода = new LinkedHashMap();
   private final Map<ResourceLocation, String> прошлая = new LinkedHashMap();
   private boolean молчит;

   public Set<String> колода(ResourceLocation вид) {
      return (Set)this.колода.computeIfAbsent(вид, (любой) -> new HashSet());
   }

   public String прошлая(ResourceLocation вид) {
      return (String)this.прошлая.get(вид);
   }

   public void молчит(boolean да) {
      this.молчит = да;
   }

   public void прошлая(ResourceLocation вид, String текст) {
      if (!this.молчит) {
         this.прошлая.put(вид, текст);
      }
   }

   public int встреч(ResourceLocation вид) {
      return (Integer)this.сколько.getOrDefault(вид, 0);
   }

   public void встретил(ResourceLocation вид) {
      if (!this.молчит) {
         this.сколько.merge(вид, 1, Integer::sum);
      }
   }

   public boolean сказанаРаз(ResourceLocation вид, String текст) {
      return this.сказаноРаз.contains(ключ(вид, текст));
   }

   public void сказалРаз(ResourceLocation вид, String текст) {
      if (!this.молчит) {
         this.сказаноРаз.add(ключ(вид, текст));
      }
   }

   public void забыть(ResourceLocation вид) {
      this.сколько.remove(вид);
      this.сказаноРаз.removeIf((к) -> к.startsWith(String.valueOf(вид) + "|"));
      this.колода.remove(вид);
      this.прошлая.remove(вид);
   }

   public Map<ResourceLocation, Integer> снимок() {
      return new LinkedHashMap(this.сколько);
   }

   private static String ключ(ResourceLocation вид, String текст) {
      String var10000 = String.valueOf(вид);
      return var10000 + "|" + текст;
   }

   public void save(CompoundTag tag) {
      CompoundTag встречи = new CompoundTag();

      for(Map.Entry<ResourceLocation, Integer> одна : this.сколько.entrySet()) {
         встречи.putInt(((ResourceLocation)одна.getKey()).toString(), (Integer)одна.getValue());
      }

      ListTag раз = new ListTag();

      for(String к : this.сказаноРаз) {
         раз.add(StringTag.valueOf(к));
      }

      CompoundTag колоды = new CompoundTag();

      for(Map.Entry<ResourceLocation, Set<String>> одна : this.колода.entrySet()) {
         ListTag сказано = new ListTag();

         for(String текст : (Set)одна.getValue()) {
            сказано.add(StringTag.valueOf(текст));
         }

         колоды.put(((ResourceLocation)одна.getKey()).toString(), сказано);
      }

      CompoundTag последние = new CompoundTag();

      for(Map.Entry<ResourceLocation, String> одна : this.прошлая.entrySet()) {
         последние.putString(((ResourceLocation)одна.getKey()).toString(), (String)одна.getValue());
      }

      CompoundTag всё = new CompoundTag();
      всё.put("сколько", встречи);
      всё.put("один раз", раз);
      всё.put("колода", колоды);
      всё.put("прошлая", последние);
      tag.put("Встречи", всё);
   }

   public void load(CompoundTag tag) {
      this.сколько.clear();
      this.сказаноРаз.clear();
      this.колода.clear();
      this.прошлая.clear();
      if (tag.contains("Встречи")) {
         CompoundTag всё = tag.getCompound("Встречи");
         CompoundTag встречи = всё.getCompound("сколько");

         for(String вид : встречи.getAllKeys()) {
            ResourceLocation кто = ResourceLocation.tryParse(вид);
            if (кто != null) {
               this.сколько.put(кто, встречи.getInt(вид));
            }
         }

         ListTag раз = всё.getList("один раз", 8);

         for(int i = 0; i < раз.size(); ++i) {
            this.сказаноРаз.add(раз.getString(i));
         }

         CompoundTag колоды = всё.getCompound("колода");

         for(String вид : колоды.getAllKeys()) {
            ResourceLocation кто = ResourceLocation.tryParse(вид);
            if (кто != null) {
               ListTag сказано = колоды.getList(вид, 8);

               for(int i = 0; i < сказано.size(); ++i) {
                  this.колода(кто).add(сказано.getString(i));
               }
            }
         }

         CompoundTag последние = всё.getCompound("прошлая");

         for(String вид : последние.getAllKeys()) {
            ResourceLocation кто = ResourceLocation.tryParse(вид);
            if (кто != null) {
               this.прошлая.put(кто, последние.getString(вид));
            }
         }

      }
   }
}
