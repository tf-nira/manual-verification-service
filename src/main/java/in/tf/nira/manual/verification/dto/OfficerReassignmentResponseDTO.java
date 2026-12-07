package in.tf.nira.manual.verification.dto;

import lombok.Data;

@Data
public class OfficerReassignmentResponseDTO {
	private String regId;
	private String status;
	private String message;
	private String stage;
	private String officerRole;
	private String previousOfficerId;
	private String assignedOfficerId;
	private String assignedOfficerName;
}
