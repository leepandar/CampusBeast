package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.Map;

@FeignClient(name = "beast-pet", fallback = PetFeignClientFallback.class)
public interface PetFeignClient {

    @GetMapping("/beast/class/{classId}")
    R<Object> getBeastByClassId(@PathVariable("classId") Long classId);

    @GetMapping("/beast/{id}")
    R<Object> getBeastById(@PathVariable("id") Long id);

    @PostMapping("/beast/class/{classId}/exp")
    R<Object> addExp(@PathVariable("classId") Long classId, @RequestBody Map<String, Object> request);

    @GetMapping("/beast/list")
    R<Object> getAllBeasts();

}