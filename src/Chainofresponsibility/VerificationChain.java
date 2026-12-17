package Chainofresponsibility;

import java.util.List;
import Factory.Partner;
import Factory.ReliefRequest;
import Factory.RequestBoard;

public class VerificationChain {
    private final RequestCheck head;
    private final RequestBoard board;

    public VerificationChain(RequestBoard board, List<Partner> partners) {
        this.board = board;
        head = new RequiredFieldsCheck();
        head.linkto(new EligibilityCheck(board, partners))
            .linkto(new ReviewerCheck())
            .linkto(new ApproveRequest());
    }

    public void check(ReliefRequest r) {
        head.handle(r);
        board.changestatus(r, r.getstatus());
    }
}
