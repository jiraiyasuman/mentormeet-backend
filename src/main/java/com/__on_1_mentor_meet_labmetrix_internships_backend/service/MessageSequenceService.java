package com.__on_1_mentor_meet_labmetrix_internships_backend.service;

import lombok.RequiredArgsConstructor;

import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.FindAndModifyOptions;

import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import org.springframework.stereotype.Service;

import com.__on_1_mentor_meet_labmetrix_internships_backend.entity.MessageSequence;

import java.util.UUID;

@Service
public class MessageSequenceService {

    private final MongoTemplate mongoTemplate;
    @Autowired
    public MessageSequenceService(MongoTemplate mongoTemplate) {
		super();
		this.mongoTemplate = mongoTemplate;
	}

	public long getNextSequence(UUID sessionId) {

        Query query = Query.query(
            Criteria.where("_id")
                    .is(sessionId.toString())
        );

        Update update = new Update()
                .inc("sequence", 1L);

        MessageSequence counter =
                mongoTemplate.findAndModify(

                    query,

                    update,

                    FindAndModifyOptions.options()
                        .returnNew(true)
                        .upsert(true),

                    MessageSequence.class
                );

        if (counter == null) {

            throw new IllegalStateException(
                "Unable to generate message sequence"
            );
        }

        return counter.getSequence();
    }
}