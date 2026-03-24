package com.Miscko.Lab_2_2.example.service;

import com.Miscko.Lab_2_2.example.exception.ResourceNotFoundException;
import com.Miscko.Lab_2_2.example.model.Client;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class ClientService {

    private final Map<Long, Client> clients = new HashMap<>();
    private final AtomicLong idGenerator = new AtomicLong(1);

    public List<Client> getAll() {
        return new ArrayList<>(clients.values());
    }

    public Client getById(Long id) {
        Client client = clients.get(id);
        if (client == null) {
            throw new ResourceNotFoundException("Client with id " + id + " not found");
        }
        return client;
    }

    public Client create(Client client) {
        Long id = idGenerator.getAndIncrement();
        client.setId(id);
        clients.put(id, client);
        return client;
    }
}