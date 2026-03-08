package com.template;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TimeRepo extends JpaRepository<TemplateApplication.TimeEntity, Long> {
}
