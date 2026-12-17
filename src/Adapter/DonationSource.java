package Adapter;

import java.util.List;
import model.DonationRecord;

public interface DonationSource {
    List<DonationRecord> readdonations();
}
