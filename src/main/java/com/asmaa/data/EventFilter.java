package com.asmaa.data;

import com.asmaa.entities.enums.EventCategory;
import com.asmaa.entities.enums.EventStatus;
import lombok.Data;

@Data
public class EventFilter {
    private String searchText;
    private EventCategory category;
    private EventStatus status;
    private Long organizerId;
}

