package org.canivora.controller;

import java.time.LocalDateTime;
import java.util.List;

import org.canivora.dto.CatelogRuleDto;
import org.canivora.dto.RequestWrapperDTO;
import org.canivora.service.CatelogRuleService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import lombok.RequiredArgsConstructor;

@ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Success response",
                content = {@Content(mediaType = "application/json",
                        schema = @Schema(implementation = CatelogRuleDto.class))})})
@CrossOrigin(origins = {"*"}, maxAge = 4800, allowCredentials = "false")
@RestController
@RequestMapping(value = "/api/v1/catalog-rule")
@RequiredArgsConstructor
public class CatelogRuleController {
    private final CatelogRuleService catelogRuleService;



    @PostMapping
    @Operation(summary = "Add catelog Rule", description = "Add catelog Rule")
    public ResponseEntity<RequestWrapperDTO<CatelogRuleDto, CatelogRuleDto>> addCatelogRule(@RequestBody CatelogRuleDto catelogRuleDto) {
        return new ResponseEntity<>(catelogRuleService.addCatelogRule(catelogRuleDto), HttpStatus.OK);
    }

    @GetMapping
    @Operation(summary = "Get All catelog Rule", description = "Get All catelog Rule")
    public ResponseEntity<RequestWrapperDTO<Object, List<CatelogRuleDto>>> getAllCatelogRule(@RequestParam Integer page,
            @RequestParam Integer size) {
        return new ResponseEntity<>(catelogRuleService.getAllCatelogRule(page, size), HttpStatus.OK);
    }

    @GetMapping("/{catalogRuleId}")
    @Operation(summary = "Get catelog Rule by id", description = "Get catelog Rule by id")
    public ResponseEntity<RequestWrapperDTO<Object, CatelogRuleDto> > getCatelogRuleById(@PathVariable("catalogRuleId") String catalogRuleId) {
        return new ResponseEntity<>(catelogRuleService.getCatelogRuleById(catalogRuleId), HttpStatus.OK);
    }

    @PutMapping
    @Operation(summary = "update catelog Rule", description = "update catelog Rule")
    public ResponseEntity<RequestWrapperDTO<Object, CatelogRuleDto>> updateCatelogRule(@RequestBody CatelogRuleDto catelogRuleDto) {
        return new ResponseEntity<>(catelogRuleService.updateCatelogRule(catelogRuleDto), HttpStatus.OK);
    }

    @DeleteMapping("/{catalogRuleId}")
    @Operation(summary = "Delete catelog Rule By Id", description = "Delete catelog Rule By Id")
    public ResponseEntity<RequestWrapperDTO<String, Object>> deleteCatelogRuleById(@PathVariable("catalogRuleId") String catalogRuleId) {
        return new ResponseEntity<>(catelogRuleService.deleteCatelogRuleById(catalogRuleId), HttpStatus.OK);
    }
    
    @PostMapping("/getAllCatelogRuleBetweenCurrentDate")
    @Operation(summary = "Get All catelog Rule", description = "Get All catelog Rule")
    public ResponseEntity<RequestWrapperDTO<Object, List<CatelogRuleDto>>> 
    getAllCatelogRuleBetweenCurrentDate(@RequestBody LocalDateTime currentDate) {
        return new ResponseEntity<>(catelogRuleService.getAllCatelogRuleBetweenCurrentDate(currentDate), HttpStatus.OK);
    }
    
}
