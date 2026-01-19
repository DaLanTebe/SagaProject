package com.demo.sagaproject.saga;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SagaStep {
    private String name;
    private String topic;
    private String nextStep;
    private String compensationStep;

    public SagaStep(String name, String topic, String nextStep) {
        this.name = name;
        this.topic = topic;
        this.nextStep = nextStep;
        this.compensationStep = null;
    }
}
