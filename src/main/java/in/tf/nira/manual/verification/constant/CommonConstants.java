package in.tf.nira.manual.verification.constant;

public class CommonConstants {
	//roles
	public static final String MVS_OFFICER_ROLE = "MVS_OFFICER";
	public static final String MVS_SUPERVISOR_ROLE = "MVS_SUPERVISOR";
	public static final String MVS_DISTRICT_OFFICER_ROLE = "MVS_DISTRICT_OFFICER";
	public static final String MVS_LEGAL_OFFICER_ROLE = "MVS_LEGAL_OFFICER";
	public static final String MVS_EXECUTIVE_DIRECTOR = "MVS_EXECUTIVE_DIRECTOR";
	public static final String MVS_SENIOR_REGISTRATION_OFFICER = "MVS_SENIOR_REGISTRATION_OFFICER";
	public static final String MVS_INTERNATIONAL_OFFICER = "MVS_INTERNATIONAL_OFFICER";
	public static final String MVS_ADMIN = "MVS_ADMIN";

	//Location hierarchy
	public static final String COUNTY_ATTRIBUTE_KEY = "county";
	public static final String DISTRICT_ATTRIBUTE_KEY = "district";
	
	
	//status
	public static final String APPROVE_STATUS = "APPROVE";
	public static final String REJECT_STATUS = "REJECT";
	public static final String ESCALATE_STATUS = "ESCALATE";
	public static final String SCHEDULE_INTERVIEW_STATUS = "SCHEDULE_INTERVIEW";
	public static final String UPLOAD_DOCUMENTS_STATUS = "UPLOAD_DOCUMENTS";
	public static final String RECOMMEND_FOR_APPROVAL_STATUS = "RECOMMEND_FOR_APPROVAL";
	
	
	public static final String VERSION = "0.1";
	public static final String CREATE_APP_ID = "tf.nira.app.create";
	public static final String GET_USER_APP_ID = "tf.nira.user.app.get";
	public static final String GET_APP_ID = "tf.nira.app.get";
	public static final String GET_CONFIG_ID = "tf.nira.config.get";
	public static final String UPDATE_APP_ID = "tf.nira.app.update";
	public static final String SCHEDULE_APP_ID = "tf.nira.app.schedule";
	public static final String UPLOAD_APP_ID = "tf.nira.app.upload";
	public static final String REASSIGN_OFFICER_ID = "tf.nira.app.reassign.officer";
	public static final String REASSIGNED_STATUS = "REASSIGNED";
	public static final String REASSIGNED_MESSAGE = "Application reassigned successfully.";
	public static final String GET_NIN_DEMOGRAPHIC = "tf.nira.app.get.demographic";
	public static final String GET_DISTRICT_OFFICE_ID = "manual.verification.get.district.office";
	public static final String GET_MATCHED_ID_DEMOGRAPHICS = "tf.nira.app.matchedId.demographic";
	

	//service
	public static final String UPDATE = "UPDATE";
	public static final String ALIEN = "Alien";
	
	//Packet-Manager
	public static final String FETCH_DOCUMENT_ID = "mosip.manual.verification.fetch.document";
	public static final String PACKET_MANAGER_REQUEST_ID = "mosip.registration.packet.reader";
	public static final String PACKET_MANAGER_REQUEST_VERSION = "v1";
	
	public static final String OUTSIDE_UGANDA="Outside Uganda";
	public static final String INSIDE_UGANDA="Inside Uganda";
	//Only to determine the role for escalating the application based on the residence status
	public static final String MVS_DISTRICT_OR_INTERNATIONAL_OFFICER_ROLE="MVS_DISTRICT_OR_INTERNATIONAL_OFFICER_ROLE";
	public static final String INTERNATIONAL_ADDRESS ="international";
	
	//id-repo
	
	public static final String NIN = "NIN";
	public static final String AIN = "AIN";
	public static final String GIVEN_NAME = "givenName";
	public static final String SURNAME = "surname";
	public static final String DATE_OF_BIRTH = "dateOfBirth";
	public static final String PHONE = "phone";
	public static final String USER_SERVICE = "userService";
	
	//age-group
	public static final String MINOR = "MINOR";
	public static final String INFANT = "INFANT";
	
	//cop
	public static final String COP_GIVEN_NAME_PREVIOUS = "copGivenNamePrevious";
	public static final String COP_SURNAME_PREVIOUS = "copSurnamePrevious";
	public static final String COP_EMAIL_PREVIOUS = "copEmailPrevious";
	public static final String COP_DATE_OF_BIRTH_PREVIOUS = "copDateOfBirthPrevious";
	public static final String COP_NIN_PREVIOUS = "copNinPrevious";
	public static final String COP_PHONE_PREVIOUS = "copPhonePrevious";
	public static final String COP_HOME_PHONE_NUMBER_PREVIOUS = "copHomePhoneNumberPrevious";
	public static final String COP_COUNTRY_CODE_PREVIOUS = "copCountryCodePrevious";
	public static final String APPLICANT_PLACE_OF_ENROLMENT_DISTRICT = "applicantPlaceOfEnrolmentDistrict";
	
	//Application status for mvs-admin
	public static final String APPROVED = "APPROVED";
	public static final String REJECTED = "REJECTED";
	
}
