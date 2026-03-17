package com.sg.threedsecure.webauth.service;

import com.sg.threedsecure.webauth.model.dto.AuthResponse;
import com.sg.threedsecure.webauth.model.dto.TransactionInitRequest;
import com.sg.threedsecure.webauth.model.entity.Transaction;
import com.sg.threedsecure.webauth.model.entity.User;
import com.sg.threedsecure.webauth.repository.TransactionRepository;
import com.sg.threedsecure.webauth.repository.UserRepository;
import com.sg.threedsecure.webauth.util.CryptoService;
import com.sg.threedsecure.webauth.util.MaskingUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.Optional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private CryptoService cryptoService;

    @Autowired
    private MaskingUtil maskingUtil;

    @Autowired
    private WebServiceClient webServiceClient;

    /**
     * Authenticate transaction - fetch details from external service
     */
    public AuthResponse authenticate(String paresId, String canal) {
        log.info("Authenticating transaction: paresId={}, canal={}", paresId, canal);

        try {
            // Call external web service to get transaction details
            AuthResponse response = webServiceClient.getTransactionDetails(paresId, canal);

            if (response != null) {
                // Save transaction to database
                Transaction transaction = new Transaction();
                transaction.setParesId(paresId);
                transaction.setMerchantId(response.getMerchantId());
                transaction.setAmount(response.getAmount());
                transaction.setCurrency(response.getCurrency());
                transaction.setCardNumber(response.getMaskedCardNumber());
                transaction.setBank(response.getBankName());
                transaction.setCanal(canal);
                transaction.setStatus("PENDING");
                transaction.setMethod(response.getMethod());
                transaction.setTransactionDate(LocalDateTime.now());

                transactionRepository.save(transaction);

                // Mask sensitive data
                response.setMaskedCardNumber(maskingUtil.maskPan(response.getMaskedCardNumber()));

                log.info("Transaction authenticated successfully: paresId={}", paresId);
                return response;
            }

        } catch (Exception e) {
            log.error("Error authenticating transaction: paresId={}", paresId, e);
        }

        return null;
    }

    /**
     * Validate password for authentication
     */
    public boolean validatePassword(String paresId, String password) {
        log.info("Validating password for paresId={}", paresId);

        try {
            Optional<Transaction> transaction = transactionRepository.findByParesId(paresId);

            if (transaction.isPresent()) {
                String cardNumber = transaction.get().getCardNumber();
                Optional<User> user = userRepository.findByCardNumber(cardNumber);

                if (user.isPresent()) {
                    User userData = user.get();

                    // Check if account is blocked
                    if (userData.isBlocked()) {
                        log.warn("Account blocked for card: {}", maskingUtil.maskPan(cardNumber));
                        return false;
                    }

                    // Verify password
                    boolean isValid = cryptoService.verifyPasswordWithSalt(
                        password,
                        userData.getSalt(),
                        userData.getPasswordHash()
                    );

                    if (isValid) {
                        // Reset failed attempts on success
                        userData.setFailedAttempts(0);
                        userRepository.save(userData);
                        log.info("Password validated successfully for card: {}", maskingUtil.maskPan(cardNumber));
                        return true;
                    } else {
                        // Increment failed attempts
                        userData.setFailedAttempts(userData.getFailedAttempts() + 1);

                        // Block account after 3 failed attempts
                        if (userData.getFailedAttempts() >= 3) {
                            userData.setBlocked(true);
                            log.warn("Account blocked after 3 failed attempts for card: {}", maskingUtil.maskPan(cardNumber));
                        }

                        userRepository.save(userData);
                        log.warn("Invalid password for card: {}", maskingUtil.maskPan(cardNumber));
                        return false;
                    }
                }
            }

        } catch (Exception e) {
            log.error("Error validating password for paresId={}", paresId, e);
        }

        return false;
    }

    /**
     * Check if OOB is available for transaction
     */
    public boolean isOobAvailable(String paresId, String cardNumber, String bank) {
        log.info("Checking OOB availability for card: {}", maskingUtil.maskPan(cardNumber));

        try {
            return webServiceClient.checkOobAvailability(cardNumber, bank);
        } catch (Exception e) {
            log.error("Error checking OOB availability", e);
            return false;
        }
    }

    /**
     * Initialize a transaction from frontend data and return paresId.
     */
    public String initTransaction(TransactionInitRequest request) {
        String paresId = UUID.randomUUID().toString();

        String rawCardNumber = request.getCardNumber() == null ? "" : request.getCardNumber();
        String normalizedCardNumber = rawCardNumber.replaceAll("\\s+", "");
        String bank = request.getBank() == null ? "DEMO_BANK" : request.getBank();
        String canal = request.getCanal() == null ? "0010" : request.getCanal();
        String merchant = request.getMerchant() == null ? "DEMO_MERCHANT" : request.getMerchant();

        BigDecimal amount = parseAmount(request.getAmount());

        Transaction transaction = new Transaction();
        transaction.setParesId(paresId);
        transaction.setMerchantId(merchant);
        transaction.setAmount(amount == null ? BigDecimal.ZERO : amount);
        transaction.setCurrency(request.getCurrency() == null ? "EUR" : request.getCurrency());
        transaction.setCardNumber(normalizedCardNumber);
        transaction.setExpiryMonth(request.getExpiryMonth());
        transaction.setExpiryYear(request.getExpiryYear());
        transaction.setBank(bank);
        transaction.setCanal(canal);
        transaction.setStatus("PENDING");
        transaction.setMethod(request.getMethod());
        transaction.setTransactionDate(LocalDateTime.now());

        transactionRepository.save(transaction);

        log.info("Initialized transaction: paresId={}, card={}, amount={} {}", paresId, maskingUtil.maskPan(normalizedCardNumber), transaction.getAmount(), transaction.getCurrency());
        return paresId;
    }

    private BigDecimal parseAmount(String amount) {
        if (amount == null || amount.trim().isEmpty()) {
            return null;
        }
        String normalized = amount.trim().replace(" ", "").replace(",", ".");
        try {
            return new BigDecimal(normalized);
        } catch (NumberFormatException e) {
            log.warn("Invalid amount format: {}", amount);
            return null;
        }
    }
}
