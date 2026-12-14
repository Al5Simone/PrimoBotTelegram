package org.example;

import org.telegram.telegrambots.client.okhttp.OkHttpTelegramClient;
import org.telegram.telegrambots.longpolling.util.LongPollingSingleThreadUpdateConsumer;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.api.objects.photo.PhotoSize;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public class MyAmazingBot implements LongPollingSingleThreadUpdateConsumer {
    private TelegramClient telegramClient = new OkHttpTelegramClient("9159949474:AAHscyEFenk7yeMTvC-5IQ5EcWCxBBTJ0hk");

    @Override
    public void consume(Update update) {
        if (downloadPhotoByFilePath(getFilePath(getPhoto(update))) != null){
            System.out.println("PHOto avviato correttamente!");
            return;
        }
        // We check if the update has a message and the message has text
        if (update.hasMessage() && update.getMessage().hasText()) {
            // Create your send message object
            /*SendMessage sendMessage = new SendMessage(String.valueOf(update.getMessage().getChatId()),
                    update.getMessage().getText());*/
            String messageText = update.getMessage().getText();
            long chatId = update.getMessage().getChatId();
            /*SendMessage sendMessage = new SendMessage(String.valueOf(update.getMessage().getChatId()),
                    "Non me ne frega un cazzo");*/
            SendMessage message = SendMessage.builder()
                    .chatId(chatId)
                    .text(messageText)
                    .build();
            IO.println(update.getMessage().getText());
            try {
                // Execute it
                telegramClient.execute(message);
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }

    }
    public PhotoSize getPhoto(Update update) {
        // Check that the update contains a message and the message has a photo
        if (update.hasMessage() && update.getMessage().hasPhoto()) {
            // When receiving a photo, you usually get different sizes of it
            List<PhotoSize> photos = update.getMessage().getPhoto();

            // We fetch the bigger photo
            return photos.stream()
                    .max(Comparator.comparing(PhotoSize::getFileSize)).orElse(null);
        }

        // Return null if not found
        return null;
    }
    public String getFilePath(PhotoSize photo) {
        Objects.requireNonNull(photo);

        if (photo.getFilePath() != null) {
            return photo.getFilePath();
        } else {
            // Use the Builder pattern for GetFile instead of empty constructor + setter
            GetFile getFileMethod = GetFile.builder()
                    .fileId(photo.getFileId())
                    .build();

            try {
                // We use the full package name or a specific import to avoid 'File' confusion
                org.telegram.telegrambots.meta.api.objects.File telegramFile = telegramClient.execute(getFileMethod);

                // Return the path on Telegram's servers
                return telegramFile.getFilePath();
            } catch (TelegramApiException e) {
                e.printStackTrace();
            }
        }

        return null;
    }
    public java.io.File downloadPhotoByFilePath(String filePath) {
        try {
            // Download the file calling AbsSender::downloadFile method
            return telegramClient.downloadFile(filePath);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }

        return null;
    }
}