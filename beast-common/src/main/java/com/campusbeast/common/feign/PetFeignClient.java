package com.campusbeast.common.feign;

import com.campusbeast.common.response.R;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "beast-pet", fallback = PetFeignClientFallback.class)
public interface PetFeignClient {

    @GetMapping("/beast/class/{classId}")
    R<Object> getBeastByClassId(@PathVariable("classId") Long classId);

    @GetMapping("/beast/{id}")
    R<Object> getBeastById(@PathVariable("id") Long id);

}