package com.candidate.command.CandidateQuery.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;
import org.springframework.data.elasticsearch.annotations.InnerField;
import org.springframework.data.elasticsearch.annotations.MultiField;

@Document(indexName = "candidates_v1")
public class CandidateSearchDocument {

    @Id
    private String id;

    @MultiField(
        mainField = @Field(type = FieldType.Text),
        otherFields = @InnerField(suffix = "keyword", type = FieldType.Keyword)
    )
    private String fullName;

    @Field(type = FieldType.Keyword)
    private String email;

    @Field(type = FieldType.Keyword)
    private String phone;

    @MultiField(
        mainField = @Field(type = FieldType.Keyword),
        otherFields = @InnerField(suffix = "text", type = FieldType.Text)
    )
    private String location;

    @MultiField(
        mainField = @Field(type = FieldType.Text),
        otherFields = @InnerField(suffix = "keyword", type = FieldType.Keyword)
    )
    private String currentTitle;

    @MultiField(
        mainField = @Field(type = FieldType.Text),
        otherFields = @InnerField(suffix = "keyword", type = FieldType.Keyword)
    )
    private String currentCompany;

    @Field(type = FieldType.Double)
    private BigDecimal yearsOfExperience;

    @Field(type = FieldType.Integer)
    private Integer noticePeriodDays;

    @Field(type = FieldType.Double)
    private BigDecimal expectedSalary;

    @Field(type = FieldType.Keyword)
    private String currency;

    @Field(type = FieldType.Text)
    private String summary;

    @Field(type = FieldType.Keyword)
    private List<String> skills;

    @Field(type = FieldType.Date)
    private Instant createdAt;

    @Field(type = FieldType.Date)
    private Instant updatedAt;

    public CandidateSearchDocument() {
    }

    public CandidateSearchDocument(
        String id,
        String fullName,
        String email,
        String phone,
        String location,
        String currentTitle,
        String currentCompany,
        BigDecimal yearsOfExperience,
        Integer noticePeriodDays,
        BigDecimal expectedSalary,
        String currency,
        String summary,
        List<String> skills,
        Instant createdAt,
        Instant updatedAt
    ) {
        this.id = id;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.location = location;
        this.currentTitle = currentTitle;
        this.currentCompany = currentCompany;
        this.yearsOfExperience = yearsOfExperience;
        this.noticePeriodDays = noticePeriodDays;
        this.expectedSalary = expectedSalary;
        this.currency = currency;
        this.summary = summary;
        this.skills = skills;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public String getId() {
        return id;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getLocation() {
        return location;
    }

    public String getCurrentTitle() {
        return currentTitle;
    }

    public String getCurrentCompany() {
        return currentCompany;
    }

    public BigDecimal getYearsOfExperience() {
        return yearsOfExperience;
    }

    public Integer getNoticePeriodDays() {
        return noticePeriodDays;
    }

    public BigDecimal getExpectedSalary() {
        return expectedSalary;
    }

    public String getCurrency() {
        return currency;
    }

    public String getSummary() {
        return summary;
    }

    public List<String> getSkills() {
        return skills;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }
}