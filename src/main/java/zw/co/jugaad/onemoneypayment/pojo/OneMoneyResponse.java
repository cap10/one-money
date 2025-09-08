package zw.co.jugaad.onemoneypayment.pojo;

import lombok.Data;


@Data
public class OneMoneyResponse {
    private int statusCode;
    /**
     * A JsonString which can be manipulated using any parser of your choice;
     */
    private String body;

    public OneMoneyResponse() {
    }

    public OneMoneyResponse(int statusCode, String body) {
        this.body = body;
        this.statusCode = statusCode;
    }
}
