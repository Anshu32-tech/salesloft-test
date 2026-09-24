package com.vis.app.dto;

import java.util.List;

public class RosterGenerationResponseDTO {

    private String status;
    private List<AssignmentDTO> draftAssignments;
    private AiSuggestionSummaryDTO aiSuggestionSummary;
    private List<WarningDTO> warnings;
    private List<UnfilledShiftDTO> unfilledShifts;
    private String refinedProposalNotes;

    public RosterGenerationResponseDTO() {
    }

    public RosterGenerationResponseDTO(String status, List<AssignmentDTO> draftAssignments,
                                      AiSuggestionSummaryDTO aiSuggestionSummary,
                                      List<WarningDTO> warnings,
                                      List<UnfilledShiftDTO> unfilledShifts,
                                      String refinedProposalNotes) {
        this.status = status;
        this.draftAssignments = draftAssignments;
        this.aiSuggestionSummary = aiSuggestionSummary;
        this.warnings = warnings;
        this.unfilledShifts = unfilledShifts;
        this.refinedProposalNotes = refinedProposalNotes;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public List<AssignmentDTO> getDraftAssignments() {
        return draftAssignments;
    }

    public void setDraftAssignments(List<AssignmentDTO> draftAssignments) {
        this.draftAssignments = draftAssignments;
    }

    public AiSuggestionSummaryDTO getAiSuggestionSummary() {
        return aiSuggestionSummary;
    }

    public void setAiSuggestionSummary(AiSuggestionSummaryDTO aiSuggestionSummary) {
        this.aiSuggestionSummary = aiSuggestionSummary;
    }

    public List<WarningDTO> getWarnings() {
        return warnings;
    }

    public void setWarnings(List<WarningDTO> warnings) {
        this.warnings = warnings;
    }

    public List<UnfilledShiftDTO> getUnfilledShifts() {
        return unfilledShifts;
    }

    public void setUnfilledShifts(List<UnfilledShiftDTO> unfilledShifts) {
        this.unfilledShifts = unfilledShifts;
    }

    public String getRefinedProposalNotes() {
        return refinedProposalNotes;
    }

    public void setRefinedProposalNotes(String refinedProposalNotes) {
        this.refinedProposalNotes = refinedProposalNotes;
    }
}