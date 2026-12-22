# Defects found while automating

Defects found in the public **Guru99 Insurance Broker System** demo while building this framework.
Each one has an automated test in `BrokerKnownDefectsTest` (group `known-defect`) that describes the **correct** behaviour, so it fails until the defect is fixed:

```bash
mvn test -DsuiteXmlFile=testng-known-defects.xml
```

The regular suites exclude this group, so they stay green.

---

### DEF-01 · Breakdown cover is not saved with the quotation
| | |
|---|---|
| **Severity** | High: the saved quote does not match what the customer chose |
| **Area** | Request Quotation → Save Quotation → Retrieve Quotation |
| **Steps** | 1. Log in · 2. Request Quotation: choose Breakdown cover "European", fill the rest · 3. Save Quotation, note the id · 4. Retrieve Quotation with that id |
| **Expected** | Breakdowncover = European |
| **Actual** | Breakdowncover is empty; every other field is saved |
| **Root cause (from page source)** | The dropdown is submitted as `name="0"` instead of `name="breakdowncover"`, so the server never receives it |
| **Test** | `BrokerKnownDefectsTest.breakdownCoverIsSaved` |

### DEF-02 · "No cover" breakdown option makes the premium "£NaN"
| | |
|---|---|
| **Severity** | Medium: the customer sees an invalid price |
| **Area** | Request Quotation → Calculate Premium |
| **Steps** | 1. Log in · 2. Request Quotation: Breakdown cover "No cover", estimated value 10000 · 3. Calculate Premium |
| **Expected** | A numeric premium (no breakdown cost) |
| **Actual** | `Premium: £NaN` |
| **Root cause (from page source)** | The option's value is the text "No cover", and the script divides it by 100 |
| **Test** | `BrokerKnownDefectsTest.noBreakdownCoverStillGivesAPremium` |

### DEF-03 · Profile tab shows no customer details
| | |
|---|---|
| **Severity** | Medium |
| **Area** | Profile tab after login |
| **Steps** | 1. Register a customer · 2. Log in · 3. Open Profile |
| **Expected** | Title, first name, surname, phone, date of birth and address of the customer |
| **Actual** | All fields are blank |
| **Test** | `BrokerKnownDefectsTest.profileShowsCustomerDetails` |
