package Model;

public class BankAccount {

    private String personName;
    private String bankName;
    private String accountType;
    private String debitAmount;
    private String creditAmount;

    public BankAccount() {
    }

    public BankAccount(String personName, String bankName, String accountType, String debitAmount, String creditAmount) {
        this.personName = personName;
        this.bankName = bankName;
        this.accountType = accountType;
        this.debitAmount = debitAmount;
        this.creditAmount = creditAmount;
    }

    public String getPersonName() {
        return personName;
    }

    public void setPersonName(String personName) {
        this.personName = personName;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public String getAccountType() {
        return accountType;
    }

    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    public String getDebitAmount() {
        return debitAmount;
    }

    public void setDebitAmount(String debitAmount) {
        this.debitAmount = debitAmount;
    }

    public String getCreditAmount() {
        return creditAmount;
    }

    public void setCreditAmount(String creditAmount) {
        this.creditAmount = creditAmount;
    }
}
