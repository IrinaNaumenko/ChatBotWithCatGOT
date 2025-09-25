package com.javarush.telegram;

import com.javarush.telegram.ChatGPTService;
import com.javarush.telegram.DialogMode;
import com.javarush.telegram.MultiSessionTelegramBot;
import com.javarush.telegram.UserInfo;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.objects.*;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.util.ArrayList;

public class TinderBoltApp extends MultiSessionTelegramBot {
    public static final String TELEGRAM_BOT_NAME = "my_first_test_ai_gpt_bot"; //TODO: добавь имя бота в кавычках
    public static final String TELEGRAM_BOT_TOKEN = "8422379860:AAGLD5X3I3jtiCijsmYpUNz685hY4rQaD8s"; //TODO: добавь токен бота в кавычках
    public static final String OPEN_AI_TOKEN = "javcgkI69gxC3ckPzxOUHNCBh/y1o00JRjNFssihxHBWKdOdr2ibmIufgWV4ld3dZrWBlRbJVJze58CHbsTrtvI7+rVKG3vCOAEKpulzC91bOlKxude9NK/N2V764mqKnhbguJ1U0EV1Wnpbit4qDoqKCfmHBB7tNmpRuM+d37TBvYwmwM8l2+jIiwPqaYxviAt2tL8UggF9VxuubtldnUGkR9/ckEPhSzHgRzaPD9fNhVhLE="; //TODO: добавь токен ChatGPT в кавычках

    private ChatGPTService chatGPT = new ChatGPTService(OPEN_AI_TOKEN);
    public TinderBoltApp() {
        super(TELEGRAM_BOT_NAME, TELEGRAM_BOT_TOKEN);
    }

    private DialogMode currentMode = null;
    private ArrayList<String> list = new ArrayList<>();

    private UserInfo me;
    private int questionCount;
    private UserInfo she;



    @Override
    public void onUpdateEventReceived(Update update) {
        String message = getMessageText();

        if(message.equals("/start")){
            currentMode = DialogMode.MAIN;
            sendPhotoMessage("main");
            String text =loadMessage("main");
            sendTextMessage(text);
            showMainMenu("генерация Tinder-профля \uD83D\uDE0E", "/profile",
                    "сообщение для знакомства \uD83E\uDD70", "/gpt",
                    "сообщение для знакомства \uD83E\uDD70", "/opener",
                    "переписка от вашего имени \uD83D\uDE08", "/message",
                    "переписка со звездами \uD83D\uDD25", "/date",
                    "задать вопрос чату GPT \uD83E\uDDE0", "/gpt");
            return;
        }

        if(message.equals("/gpt")) {
            currentMode = DialogMode.GPT;
            sendPhotoMessage("gpt");
            String text =loadMessage("gpt");
            sendTextMessage(text);
            return;
        }

        if(currentMode == DialogMode.GPT && !isMessageCommand()){
            String promt = loadPrompt("gpt");
            Message mess = sendTextMessage("Подожди пару минут чат GPT думает...");
            String answer = chatGPT.sendMessage(promt, message);
            updateTextMessage(mess,answer);
            return;
        }
        //command date
        if(message.equals("/date")) {
            currentMode = DialogMode.DATE;
            sendPhotoMessage("date");
            String text =loadMessage("date");
            sendTextButtonsMessage(text,
                    "Ариана Гранде","date_grande",
                     "Марго Робби","date_robble",
                    "Зендея","date_zendaya",
                    "Райн Гослинг","date_gosling",
                    "Том Хардт ","date_hardy"
                    );
            return;
        }

        if(currentMode == DialogMode.DATE && !isMessageCommand()) {
            String query = getCallbackQueryButtonKey();
            if(query.startsWith("date_")){
                sendPhotoMessage(query);
                sendTextMessage("Отличный выбор! \n  Твоя задача пригласить девушку/парня на свидание \uD83D за 5 сообщений");

                String promt = loadPrompt(query);
                chatGPT.setPrompt(promt);
                return;
            }
            Message mess = sendTextMessage("Подожди, девушка набнрает текс...");
            String answer = chatGPT.addMessage( message);
            updateTextMessage(mess,answer);
            return;
        }

//command massage
        if(message.equals("/message")) {
            currentMode = DialogMode.MESSAGE;
            sendPhotoMessage("message");
            sendTextButtonsMessage("Приглашение в чат вашу переписку", "Следущее сообщение","message_next",
                    "Пригласить на свидание","message_date");
            return;
        }
        if(currentMode == DialogMode.MESSAGE){
            String querry = getCallbackQueryButtonKey();
            if (querry.startsWith("message_")){

            String promt = loadPrompt(querry);
            String userChatHistory = String.join("\n\n", list);
            Message mess = sendTextMessage("Подожди пару минут чат GPT думает...");
            String answer = chatGPT.sendMessage(promt, userChatHistory);//10 sec
            updateTextMessage(mess, answer);
            return;
            }
            list.add(message);
            return;
        }
        //PROFILE
        if(message.equals("/profile")){
            currentMode = DialogMode.PROFILE;
            sendPhotoMessage("profile");
            me = new UserInfo();
            questionCount = 1;
            sendTextMessage("Сколько вам лет?");
            return;
        }
        if(currentMode == DialogMode.PROFILE && !isMessageCommand()){
            switch (questionCount){
                case 1:
                me.age =message;
                questionCount =2;
                sendTextMessage("Кем ты работаешь?");
                return;
                case 2:
                    me.occupation = message;
                    questionCount = 3;
                    sendTextMessage(" У вас есть хобби?");
                    return;
                case 3:
                    me.hobby = message;
                    questionCount =4;
                    sendTextMessage("Что вам не нравится влюдях?");
                    return;
                case 4:
                    me.annoys = message;
                    questionCount =5;
                    sendTextMessage("Цель знакомства?");
                    return;
                case 5:
                    me.goals = message;

                    String aboutMyself = me.toString();
                    String prompt =loadPrompt("profile");
                    Message mess = sendTextMessage("Подожди пару минут чат GPT \uD83E\uDDE0 думает...");
                    String answer = chatGPT.sendMessage(prompt, aboutMyself);
                    updateTextMessage(mess, answer);
                    return;
            }


        return;
    }
        //OPENER
        if(message.equals("/opener") && !isMessageCommand()) {
            currentMode = DialogMode.OPENER;
            sendPhotoMessage("opener");
            she = new UserInfo();
            questionCount = 1;
            sendTextMessage("Имя девушки");
            return;
        }
        if(currentMode == DialogMode.OPENER) {
            switch (questionCount){
                case 1:
                    she.name = message;
                    questionCount = 2;
                    sendTextMessage("Сколько ей лет?");
                    return;
                case 2:
                    she.age = message;
                    questionCount = 3;
                    sendTextMessage("Есть ли у неё хобби?");
                    return;
                case 3:
                    she.hobby = message;
                    questionCount = 4;
                    sendTextMessage("Кем она работает?");
                    return;
                case 4:
                    she.occupation = message;
                    questionCount = 5;
                    sendTextMessage("Цель знакомства?");
                    return;
                case 5:
                    she.occupation = message;
                    String aboutFriend = message;
                    String prompt =loadPrompt("opener");
                    Message mess = sendTextMessage("Подожди пару минут чат GPT \uD83E\uDDE0 думает...");
                    String answer = chatGPT.sendMessage(prompt, aboutFriend);
                    updateTextMessage(mess, answer);
                    return;
            }

            return;
        }
        sendTextMessage("_Привет!_");

        sendTextMessage("Вы написали " +message);
        //TODO: основной функционал бота будем писать здесь
        sendTextButtonsMessage("Выбери режим работы:", "Старт", "start",
                "Стоп", "stop");


    }

    public static void main(String[] args) throws TelegramApiException {
        TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
        telegramBotsApi.registerBot(new TinderBoltApp());
    }
}
