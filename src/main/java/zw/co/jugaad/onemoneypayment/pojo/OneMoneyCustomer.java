package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;

import java.time.Instant;

@Data
public class OneMoneyCustomer {
    private String mobile;

    //    Format ddMMyyyy
    private String dateOfBirth;

    //    2: Male, 1: Female
    private String gender;

    private String firstName;
    private String lastName;
    private String email;
    private String address;

    private String idType;
    private String idNumber;
    private String nationality;
    private String cityCode;

    //    Format ddMMyyyy
    private String idExpiringDate;
    //    Format ddMMyyyy
    private String idEffectiveDate;

    private String identifierType;
    private String identifier;
    private String securityCredential;

//    ID Pictures;
    private String customerIdentificationPhotoOne;
    private String customerIdentificationPhotoTwo;
    private String customerIdentificationPhotoThree;

//    Face Pictures
    private String customerFacialPhotoOne;
    private String customerFacialPhotoTwo;
    private String customerFacialPhotoThree;

//    Customer Signature
    private String customerSignsAgreement;

    private String timestamp = Instant.now().getEpochSecond() + "000";
    private String random = Instant.now().getEpochSecond() + "000";
}

