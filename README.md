<div align="center">

# 🧠 DocMind AI
### Full-Stack Retrieval-Augmented Generation (RAG) Intelligent Document Assistant

Upload documents, index vector embeddings in PostgreSQL (`pgvector`), and chat with or semantically search your files in real time with verifiable, context-grounded answers.

[![Live Demo](https://img.shields.io/badge/Live_Demo-Vercel-000000?style=for-the-badge&logo=vercel&logoColor=white)](https://docmind-rag-assistant-nine.vercel.app/)
[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-Spring_AI-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)](https://spring.io/projects/spring-ai)
[![React](https://img.shields.io/badge/React-TypeScript-20232A?style=for-the-badge&logo=react&logoColor=61DAFB)](https://react.dev/)
[![PostgreSQL](https://img.shields.io/badge/Supabase-pgvector-3ECF8E?style=for-the-badge&logo=supabase&logoColor=white)](https://supabase.com/)

[🚀 Launch Live App](https://docmind-rag-assistant-nine.vercel.app/) • [💻 Source Code](https://github.com/manishniet2004/docmind-rag-assistant)

</div>

> **⏱️ Cold-Start Notice:** The backend API is hosted on Render's free tier. The very first request after an idle period may take **~30–50 seconds** to wake up.

---

## ✨ Key Features

<table>
  <tr>
    <td width="33%" valign="top">
      <h3>📄 Smart Ingestion & Chunking</h3>
      Extracts selectable text, splits documents into overlapping semantic chunks, generates vector embeddings, and indexes them inside <code>pgvector</code> with strict user-level isolation.
    </td>
    <td width="33%" valign="top">
      <h3>⚡ Real-Time Streaming Chat</h3>
      Uses <b>Server-Sent Events (SSE)</b> via <code>/api/v1/chat/stream</code> to stream grounded answers token-by-token directly from retrieved document context.
    </td>
    <td width="33%" valign="top">
      <h3>🔍 Semantic Search & Filters</h3>
      Goes beyond exact keyword matching (<code>Ctrl+F</code>) using cosine similarity—complete with file scoping, intent filters (<b>All, Clauses, Facts & Data, Definitions</b>), <b>Top Results</b>, and <b>Min Similarity (%)</b> sliders.
    </td>
  </tr>
</table>

---

## 🏗️ System Architecture

```text
┌─────────────────────────────┐         HTTPS / REST & SSE          ┌───────────────────────────────────┐
│   React + TypeScript UI     │ ──────────────────────────────────▶ │   Spring Boot + Spring AI (Java 21)│
│   (Vite + Tailwind CSS)     │      VITE_API_BASE_URL Routing      │   Spring Security + Stateless JWT │
│       Hosted on Vercel      │ ◀────────────────────────────────── │          Hosted on Render         │
└─────────────────────────────┘       /api/v1/chat/stream (SSE)     └─────────────────┬─────────────────┘
                                                                                      │ JDBC + SSL
                                                                                      ▼
                                                                    ┌───────────────────────────────────┐
                                                                    │     Supabase Cloud PostgreSQL     │
                                                                    │     pgvector Vector Embeddings    │
                                                                    └───────────────────────────────────┘
## 📑 Project Documentation & Walkthrough

[![View Project PDF](https://img.shields.io/badge/View_Project_PDF-Google_Drive-4285F4?style=for-the-badge&logo=googledrive&logoColor=white)](https://drive.google.com/file/d/1n5xJ7oUFRwUtTr_F8mX1EEvalNdcZqH0/preview)

- 🔗 **[Open Full PDF Preview](https://drive.google.com/file/d/1n5xJ7oUFRwUtTr_F8mX1EEvalNdcZqH0/preview)**
- ⬇️ **[Download / View on Google Drive](https://drive.google.com/file/d/1n5xJ7oUFRwUtTr_F8mX1EEvalNdcZqH0/view?usp=sharing)**
