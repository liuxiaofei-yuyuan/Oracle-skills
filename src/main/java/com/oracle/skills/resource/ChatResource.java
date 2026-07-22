package com.oracle.skills.resource;

import com.oracle.skills.model.ChatRequest;
import com.oracle.skills.model.ChatResponse;
import com.oracle.skills.service.ChatService;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

@Path("/chat")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class ChatResource {

    private final ChatService chatService;

    public ChatResource(ChatService chatService) {
        this.chatService = chatService;
    }

    @POST
    public ChatResponse chat(ChatRequest request) {

        long begin = System.currentTimeMillis();

        if (request == null ||
                request.getQuestion() == null ||
                request.getQuestion().trim().isEmpty()) {

            return new ChatResponse(
                    false,
                    "问题不能为空",
                    0);

        }

        try {

            String answer =
                    chatService.chat(
                            request.getQuestion());

            return new ChatResponse(
                    true,
                    answer,
                    System.currentTimeMillis() - begin);

        } catch (Exception e) {

            e.printStackTrace();

            return new ChatResponse(
                    false,
                    e.getMessage(),
                    System.currentTimeMillis() - begin);

        }

    }

}