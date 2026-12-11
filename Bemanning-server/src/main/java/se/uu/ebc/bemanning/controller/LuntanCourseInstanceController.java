package se.uu.ebc.bemanning.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestBody;

import se.uu.ebc.bemanning.service.CourseService;
import se.uu.ebc.luntan.vo.CourseInstanceVO;
import se.uu.ebc.rec.CourseInstanceRec;
import se.uu.ebc.rec.CourseRec;
import se.uu.ebc.enums.EventType;

import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;


@RestController
@CrossOrigin(origins = {"http://localhost:1962","http://localhost:1841","http://localhost:8080"})
@Slf4j
public class LuntanCourseInstanceController {

	private final CourseService courseService;

	public LuntanCourseInstanceController (CourseService courseService) {
		this.courseService = courseService;
	}

    @PostMapping("/blablus/cis/webhook-endpoint")
    public void handleCIWebhook(@RequestBody CourseInstanceRec payload, @RequestHeader Map<String, String> headers) {
        log.info("Received a course instance webhook!");
        headers.forEach((key, value) -> log.info("Header: {} = {}", key, value));
        log.info("Payload: {}", payload);
        // Process the event based on its type
        switch (payload.eventType()) {
            case EventType.CREATE:
                log.info("A new course instance was created: {}", payload);
                // Add logic to handle creation
                break;
            case EventType.UPDATE:
                log.info("A course instance was updated: {}", payload);
                // Add logic to handle update
                break;
            case EventType.DELETE:
                log.info("A course instance was deleted: {}", payload);
                // Add logic to handle  deletion
                break;
            default:
                log.warn("Received an unknown event type: {}", payload.eventType());
                break;
        }
    }

    @PostMapping("/blablus/courses/webhook-endpoint")
    public void handleCourseWebhook(@RequestBody CourseRec payload, @RequestHeader Map<String, String> headers) {
        log.info("Received a course webhook!");
        headers.forEach((key, value) -> log.info("Header: {} = {}", key, value));
        log.info("Payload: {}", payload);
        // Process the event based on its type
        switch (payload.eventType()) {
            case EventType.CREATE:
                log.info("A new course was created: {}", payload);
                // Add logic to handle creation
                break;
            case EventType.UPDATE:
                log.info("A course was updated: {}", payload);
                // Add logic to handle update
                break;
            case EventType.DELETE:
                log.info("A course was deleted: {}", payload);
                // Add logic to handle  deletion
                break;
            default:
                log.warn("Received an unknown event type: {}", payload.eventType());
                break;
        }
    }

}
