package me.whizvox.skyislands.json;

import com.google.gson.*;
import me.whizvox.skyislands.i18n.Messages;

import java.lang.reflect.Type;

public class MessagesSerializer implements JsonSerializer<Messages>, JsonDeserializer<Messages> {

  @Override
  public Messages deserialize(JsonElement json, Type typeOfT, JsonDeserializationContext context) throws JsonParseException {
    Messages dst = new Messages();
    json.getAsJsonObject().entrySet().forEach(entry ->
        dst.miniMessageTranslations().put(entry.getKey(), entry.getValue().getAsString())
    );
    return dst;
  }

  @Override
  public JsonElement serialize(Messages src, Type typeOfSrc, JsonSerializationContext context) {
    JsonObject root = new JsonObject();
    src.miniMessageTranslations().forEach(root::addProperty);
    return root;
  }

}
