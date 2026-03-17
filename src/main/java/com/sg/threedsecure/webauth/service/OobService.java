package com.sg.threedsecure.webauth.service;

import com.sg.threedsecure.webauth.model.entity.Transaction;
import com.sg.threedsecure.webauth.repository.TransactionRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class OobService {

    private static final Logger log = LoggerFactory.getLogger(OobService.class);

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private WebServiceClient webServiceClient;

    /**
     * Process Out-of-Band authentication
     */
    public String processOobAuthentication(String paresId, String cardNumber, String bank, String canal) {
        log.info("Processing OOB authentication for paresId={}, canal={}", paresId, canal);

        try {
            Optional<Transaction> transaction = transactionRepository.findByParesId(paresId);

            if (transaction.isPresent()) {
                // Call OOB push service
                String pushResult = webServiceClient.pushOobAuthentication(cardNumber, bank, canal);

                if (pushResult != null) {
                    // Update transaction status
                    Transaction trans = transaction.get();
                    trans.setStatus("OOB_PENDING");
                    transactionRepository.save(trans);

                    log.info("OOB push sent successfully");
                    return pushResult;
                }
            }

        } catch (Exception e) {
            log.error("Error processing OOB authentication", e);
        }

        return null;
    }

    /**
     * Verify OOB status
     */
    public boolean verifyOobStatus(String paresId) {
        log.info("Verifying OOB status for paresId={}", paresId);

        try {
            Optional<Transaction> transaction = transactionRepository.findByParesId(paresId);

            if (transaction.isPresent()) {
                // Call OOB verification service
                boolean isApproved = webServiceClient.verifyOobStatus(paresId);

                if (isApproved) {
                    Transaction trans = transaction.get();
                    trans.setStatus("OOB_APPROVED");
                    transactionRepository.save(trans);

                    log.info("OOB verification successful");
                    return true;
                } else {
                    Transaction trans = transaction.get();
                    trans.setStatus("OOB_REJECTED");
                    transactionRepository.save(trans);

                    log.warn("OOB verification failed");
                    return false;
                }
            }

        } catch (Exception e) {
            log.error("Error verifying OOB status", e);
        }

        return false;
    }
}
