# Smart Phonebook

**Course:** MCA Semester I — Data Structures Lab (Java)  
**Type:** Privacy-First, In-Memory Console Contact & Small-Business CRM Utility

Smart Phonebook is a pure-Java console application built around hand-written data structures and algorithms (no `java.util` collection classes or `Arrays.sort`). It stores contacts strictly in memory, keeps phone numbers masked behind a PIN by default, and attaches lightweight CRM context to every contact.

---

## 1. Project Idea & How It Differs from Truecaller

Truecaller and similar caller-ID apps rely on uploading contact lists to remote servers, exposing raw numbers, showing ads, and giving minimal context beyond a caller name or spam label. **Smart Phonebook** takes the opposite approach for personal and small-business contact management:

| Aspect | Truecaller-style Apps | Smart Phonebook |
| :--- | :--- | :--- |
| **Privacy** | Cloud-backed directories with contact syncing | **Privacy-first & in-memory:** data lives only in RAM for the session (cleared on exit). Phone numbers are **masked by default** (e.g., `98******33`) and require a 4-digit PIN (default `1234`, max 3 attempts) to reveal. |
| **Context per Contact** | Primarily name and spam score | Stores **tags** (`LEAD`, `PAID`, `PENDING`, `PERSONAL`, `NONE`), free-text **notes**, **call history** (`callCount` and `lastCalled` timestamp), and **follow-up reminder dates** (`OVERDUE` / `DUE TODAY`). |
| **Small-Business Use** | Generic consumer caller ID | Tailored for local tradespeople, freelancers, and small shops—track inquiries (`LEAD`), pending invoices (`PENDING`), regular buyers (`PAID`), and scheduled callbacks in one place. |
| **Search Capability** | Exact name or number lookup | **Smarter multi-word search:** enter space-separated keywords (e.g., `plumber andheri` or `invoice pune`) to match across name, city, tag, and notes together. |
| **User Experience** | Ad-supported, network-dependent | **No ads**, zero tracking, completely offline. |

---

## 2. Data Structures & Algorithms Used

Every core structure is implemented manually from scratch:

| Data Structure / Algorithm | Class | Where & Why It Is Used | Complexity |
| :--- | :--- | :--- | :--- |
| **Doubly Linked List** (`Node` with `prev`, `next`, `head`, `tail`) | `ContactList` | Primary in-memory storage for all contacts. Supports tail insertion, `O(1)` node unlinking once found on delete, and both forward (`head -> tail`) and backward (`tail -> head`) traversal. | Insert / Delete / Search: `O(n)` (`O(1)` unlink & `O(1)` count) |
| **Array-based Stack** (LIFO, fixed capacity `10`) | `RecycleBin` | Stores deleted contacts (`push` on delete, `pop` on restore) so the most recently deleted contact can be recovered with its tag and notes intact. | `push`, `pop`, `isEmpty`, `isFull`: `O(1)` |
| **Circular Queue** (FIFO, fixed capacity `5`) | `RecentCalls` | Tracks the last 5 calls using `front`, `rear`, and modulo wrap-around (`% CAPACITY`). Automatically dequeues the oldest call when full before enqueueing the new call. | `enqueue`, `dequeue`: `O(1)` |
| **Merge Sort** (recursive, stable) | `SortSearch` | Copies contacts into a plain `Contact[]` array and sorts them alphabetically (case-insensitive, A → Z) without using `Arrays.sort`. | `O(n log n)` time, `O(n)` space |
| **Linear Search** | `ContactList`, `SortSearch` | Used in `ContactList` for duplicate-phone checks, exact lookup, partial name/phone search, multi-word `smartSearch` (`O(n * w)`), tag filtering, and due follow-up scanning; also implemented in `SortSearch.linearSearchByName` for comparison benchmarking. | `O(n)` (`O(n * w)` for `w` smart-search words) |
| **Binary Search** | `SortSearch` | `SortSearch.binarySearchByName` searches an exact name on the Merge-Sorted `Contact[]` array and prints its comparison count side by side with Linear Search. | `O(log n)` |

---

## 3. How to Compile and Run

**Prerequisites:** Java Development Kit (JDK 8 or later). No external libraries are needed.

From the project root directory:

```bash
javac *.java
java Main
```

> **Note:** On startup, `Main` preloads 8 sample contacts across different cities, tags, notes, and follow-up dates. The default privacy PIN is `1234` (stored in memory only).

---

## 4. Menu Reference (Options `0` to `20`)

| Option | Label | Description |
| :---: | :--- | :--- |
| `1` | Add contact | Adds a new contact (name, 7–15 digit unique phone, optional city, tag, and notes) to `ContactList`. |
| `2` | Delete contact (by name or phone) | Removes a contact matching an exact name or phone and pushes it onto `RecycleBin`. |
| `3` | Modify contact | Updates name, phone, city, tag, or notes for an existing contact (blank keeps the current value). |
| `4` | Search by name (linear) | Case-insensitive partial name search across `ContactList`. |
| `5` | Search by phone (linear) | Partial or exact digit match across stored phone numbers. |
| `6` | Smart search (multi-word) | Matches contacts containing **all** space-separated keywords across name, city, tag, and notes. |
| `7` | Filter by tag | Lists all contacts matching `LEAD`, `PAID`, `PENDING`, `PERSONAL`, or `NONE`. |
| `8` | Display all (forward) | Traverses the doubly linked list from `head` to `tail` (insertion order). |
| `9` | Display all (backward) | Traverses the doubly linked list from `tail` to `head` using `prev` pointers. |
| `10` | Count contacts | Displays the total number of active contacts in `ContactList`. |
| `11` | Restore last deleted | Pops the most recently deleted contact from `RecycleBin` and re-inserts it into `ContactList`. |
| `12` | View recycle bin | Displays deleted contacts in LIFO order (most recently deleted first, max 10). |
| `13` | Call a contact | Simulates calling a contact, increments `callCount`, updates `lastCalled`, and enqueues it in `RecentCalls`. |
| `14` | View recent calls | Displays up to 5 recent calls from `RecentCalls` (most recent first). |
| `15` | Sort by name and display | Copies contacts to an array, sorts them with manual Merge Sort, and prints A → Z. |
| `16` | Binary search by name | Sorts contacts with Merge Sort, runs both Linear Search and Binary Search, and compares comparison counts. |
| `17` | Set follow-up reminder | Sets or clears a contact's `followUpDate` (`yyyy-MM-dd`). |
| `18` | Show due follow-ups | Scans `ContactList` for reminders due today or earlier (`DUE TODAY` / `OVERDUE`). |
| `19` | Reveal / Hide numbers | Unmasks phone numbers after verifying the 4-digit PIN (up to 3 attempts), or re-masks them. |
| `20` | Change PIN | Updates the in-memory 4-digit PIN after verifying the current PIN. |
| `0` | Exit | Exits the application and clears all in-memory data. |

---

## 5. DSA Lab Practical Mapping

> **Important:** Practical numbers below use placeholders (`P-1`, `P-2`, `P-5`, `P-7`, `P-10`) — **verify against lab manual** before final submission.

| Class | Role in Project | Core DSA Topic | Lab Practical *(verify against lab manual)* |
| :--- | :--- | :--- | :--- |
| `SortSearch` (`linearSearchByName`, `binarySearchByName`) | Exact-name search & comparison count benchmark | Linear Search & Binary Search | `P-1` *(verify against lab manual)* |
| `RecycleBin` | Undo / restore recently deleted contacts | Array-based Stack (LIFO) | `P-2` *(verify against lab manual)* |
| `RecentCalls` | Fixed-size recent call history | Circular Queue (FIFO) | `P-5` *(verify against lab manual)* |
| `ContactList` | Primary contact store & multi-field queries | Doubly Linked List & Linear Traversal | `P-7` *(verify against lab manual)* |
| `SortSearch` (`mergeSort`) | Alphabetical contact sorting (A → Z) | Merge Sort | `P-10` *(verify against lab manual)* |
| `Contact` | Contact entity (ID, phone validation, tags, notes, call/follow-up fields) | Abstract Data Type / Record Model | Supporting model for `P-1`, `P-2`, `P-5`, `P-7`, `P-10` *(verify against lab manual)* |
| `PrivacyGuard` | Console phone masking & 4-digit PIN guard | Utility / Access Control Helper | Supporting utility *(verify against lab manual)* |
| `Main` | Interactive 0–20 console menu & sample data | Driver Program | Integrates `P-1`, `P-2`, `P-5`, `P-7`, `P-10` *(verify against lab manual)* |

---

## 6. Future Work (MERN Version)

Moving from an academic in-memory Java prototype to a production web application using the **MERN stack (MongoDB, Express, React, Node.js)** opens up the following enhancements:

- **Real Encryption:** Replace the in-memory PIN check with salted password/PIN hashing (bcrypt/Argon2), encrypted-at-rest phone numbers/notes, and HTTPS/TLS transport security.
- **Persistent Storage:** Persist contacts, call logs, recycle bin items, and follow-up schedules in MongoDB with indexed text search and automated backups.
- **WhatsApp & Call Integration:** Add one-click WhatsApp messaging (`wa.me` / WhatsApp Business API) and `tel:` / VoIP call triggers that automatically log call timestamps and durations.
- **Cloud Sync:** Expose RESTful/WebSocket APIs via Express and Node.js so contacts, tags, and follow-up reminders stay synchronized across desktop and mobile React clients.
- **Multi-User Support:** Add user authentication (JWT/OAuth), role-based access control, and shared team workspaces so small businesses can collaborate on customer leads and follow-ups.
