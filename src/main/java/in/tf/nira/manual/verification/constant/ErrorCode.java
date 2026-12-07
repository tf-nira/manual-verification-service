package in.tf.nira.manual.verification.constant;

public enum ErrorCode {
	INVALID_COLUMN("MVS-001", "Invalid column received : %s"),
	INVALID_PAGINATION_VALUE("MVS-002", "Invalid pagination value received pagestart:%d and pagefetch:%d"),
	FILTER_TYPE_NOT_AVAILABLE("MVS-003", "Filter type is missing"),
	MISSING_FILTER_COLUMN("MVS-004", "Column is missing in request"),
	INVALID_SORT_INPUT("MVS-005", "Missing sort field or sort type values"),
	INVALID_BETWEEN_VALUES("MVS-006", "Invalid fromValue or toValue"),
	INVALID_PAGINATION("MVS-007", "Pagination cannot be null"),
	INVALID_SORT_TYPE("MVS-008", "Sort type %s is not supported"),
	ERROR_OCCURED_WHILE_SORTING("MVS-009", "Error occured while sorting"),
	INVALID_COLUMN_VALUE("MVS-010", "Invalid value present for the given column"),
	INVALID_SORT_FIELD("MVS-011", "Invalid sort field %s"), 
	INVALID_VALUE("MVS-012", "Invalid filter value"),
	INVALID_VALUES("MVS-013", "Invalid filter values"),
	FAILED_TO_FETCH_CLAIMS("MVS-014","Failed to fetch claims from mapping file"),
	FAILED_TO_FETCH_ACRVALUES("MVS-015","failed to fetch acr values from mapping file"),
	INVALID_VALUE_VALUES("MVS-016", "Both value and values cannot be present"),
	INVALID_STATUS_VALUE("MVS-017", "Invalid status value"),
	ESCALATION_NOT_ALLOWED("MVS-018", "Application already escalated to highest level"),
	SCHEDULE_INTERVIEW_NOT_ALLOWED("MVS-019", "%s not allowed to schedule interview"),
	DOCUMENT_UPLOAD_NOT_ALLOWED("MVS-020", "%s not allowed to upload documents"),
	INVALID_APP_ID("MVS-021", "Invalid Application Id"),
	OFFICER_FOR_ROLE_NOT_AVAILABLE("MVS-022", "Officer for %s role not available for assignment"),
	OFFICER_FOR_ID_NOT_AVAILABLE("MVS-023", "Officer not available for assignment"),
	NO_APPS_FOR_USER("MVS-024", "No applications assigned to the user"),
	API_NOT_ACCESSIBLE_EXCEPTION("MVS-025", "API not accessible"),
	PACKET_MANAGER_UPLOAD_FAILED("MVS-026", "Failed to upload packet to Packet Manager "),
	INVALID_PACKET_MANAGER_RESPONSE("MVS-027", "Received response from Packet Manager "),
	EMAIL_NOTIFICATION_FAILED("MVS-028", "Failed to send email notification "),
	FAILED_EMAIL_NOTIFICATION_RESPONSE("MVS-029", "Received error response from notifier "),
	DATA_SHARE_FETCH_FAILED("MVS_031", "Unable to fetch with data share url"),
	SMS_NOTIFICATION_FAILED("MVS-032", "Failed to send sms notification "),
	FAILED_SMS_NOTIFICATION_RESPONSE("MVS-033", "Received error response from notifier "),
	AUTHENTICATION_FAILED("MVS-034", "Authentication failed "),
	FAILED_AUTHENTICATION_RESPONSE("MVS-035", "Received error response for authentication "),
	NO_OFFICER_FOR_DISTRICT("MVS-036", "No Officer available for district: %s"),
	DISTRICT_NOT_PRESENT("MVS-037", "District value cannot be null"),
	UNKNOWN_ERROR("MVS-038", "Unknown error occured"),
	IDREPO_FETCH_FAILED("MVS-039", "Failed to fetch details from idrepo "),
	INVALID_IDREPO_RESPONSE("MVS-040", "Received response from IDREPO "),
	GET_TEMPLATE_FAILED("MVS-041", "Failed to get notification template "),
	FAILED_GET_TEMPLATE_RESPONSE("MVS-042", "Received error response for get template "),
	DOCUMENT_FETCH_ERROR("MVS-APP-008", "Error occurred while fetching document"),
	NO_OFFICER_FOR_REGION("MVS-043", "No Officer available for region: %s"),
	INVALID_COUNTRY_NAME("MVS-ERR-301", "Country name cannot be empty or null"),
    REGION_NOT_FOUND("MVS-ERR-302", "No region mapping found for country: %s"),
    REGION_LOOKUP_ERROR("MVS-ERR-303", "Error occurred while looking up region for country"),
	INVALID_REQUEST("MVS-ERR-303","District name cannot be null or empty"),
	DATA_NOT_FOUND("MVS-ERR-304","District office not found for the given district"),
	DEMOGRAPHIC_MODIFY_NOT_ALLOWED("MVS_ERR_306","%s not allowed to modify details" ),
	PACKET_MANAGER_FETCH_FAILED("MVS-044", "Failed to fetch details from Packet Manager"),
	PACKET_INFO_NOT_FOUND("MVS-045", "Packet Info not found from Packet Manager"),
	USER_NOT_AUTHORIZED("MVS-ERR-305","User unauthorized to take the action"),
	MISSING_INPUT_PARAMETER("MVS-046", "Missing input parameter: %s"),
	APPLICATION_ALREADY_PROCESSED("MVS-047", "Reassignment failed. The application has already been processed."),
	APPLICATION_NOT_ASSIGNED("MVS-048", "Reassignment failed. Application %s is not assigned to any officer"),
	INVALID_OFFICER_ROLE("MVS-049", "Reassignment failed. Officer role %s is not available"),
	OFFICER_NOT_FOUND_FOR_ROLE("MVS-050", "Reassignment failed. The selected officer's account is inactive."),
	APPLICATION_ALREADY_ASSIGNED_TO_OFFICER("MVS-051", "Application %s is already assigned to officer %s with role %s"),
	OFFICER_ROLE_MISMATCH("MVS-052", "Reassignment failed. Please select an officer with the same role as the currently assigned officer."),
	REASSIGNMENT_NOT_ALLOWED_FOR_ROLE("MVS-053", "Reassignment is not allowed for role %s"),
	REASSIGN_APPLICATION_NOT_FOUND("MVS-054", "Reassignment failed. Application was not found in MVS."),
	REASSIGNMENT_UNEXPECTED_ERROR("MVS-055", "Reassignment failed due to an unexpected error. Please try after sometime."),
	MULTIPLE_OFFICERS_WITH_NAME("MVS-056", "Reassignment failed. More than one officer found with the selected name.");
	/**
	 * The error code.
	 */
	private final String errorCode;
	/**
	 * The error message.
	 */
	private final String errorMessage;

	/**
	 * Constructor for MasterdataSearchErrorCode.
	 * 
	 * @param errorCode    the error code.
	 * @param errorMessage the error message.
	 */
	private ErrorCode(final String errorCode, final String errorMessage) {
		this.errorCode = errorCode;
		this.errorMessage = errorMessage;
	}

	/**
	 * Getter for error code.
	 * 
	 * @return the error code.
	 */
	public String getErrorCode() {
		return errorCode;
	}

	/**
	 * Getter for error message.
	 * 
	 * @return the error message.
	 */
	public String getErrorMessage() {
		return errorMessage;
	}
}
