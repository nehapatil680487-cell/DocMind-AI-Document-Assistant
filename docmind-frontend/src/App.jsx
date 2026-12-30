import { useEffect, useState } from "react";
import "./App.css";

function App() {
  const [file, setFile] = useState(null);
  const [documents, setDocuments] = useState([]);
  const [documentId, setDocumentId] = useState("");
  const [question, setQuestion] = useState("");
  const [answer, setAnswer] = useState("");
  const [message, setMessage] = useState("");
  const [loading, setLoading] = useState(false);

  async function fetchDocuments() {
    try {
      const response = await fetch("http://localhost:8080/documents/all");
      if (!response.ok) throw new Error("Unable to load documents");
      setDocuments(await response.json());
    } catch (error) {
      setMessage(error.message);
    }
  }

  useEffect(() => {
    fetchDocuments();
  }, []);

  async function uploadDocument() {
    if (!file) {
      setMessage("Please select a PDF.");
      return;
    }

    const formData = new FormData();
    formData.append("file", file);

    try {
      setLoading(true);
      setMessage("Uploading PDF...");

      const response = await fetch(
        "http://localhost:8080/documents/upload",
        { method: "POST", body: formData }
      );

      const result = await response.text();
      if (!response.ok) throw new Error(result);

      setMessage(result);
      setFile(null);
      await fetchDocuments();
    } catch (error) {
      setMessage("Upload failed: " + error.message);
    } finally {
      setLoading(false);
    }
  }

  async function askQuestion() {
    if (!documentId || !question.trim()) {
      setAnswer("Select a document and enter your question.");
      return;
    }

    try {
      setLoading(true);
      setAnswer("DocMind is thinking...");

      const url =
        "http://localhost:8080/api/ask?question=" +
        encodeURIComponent(question) +
        "&documentId=" +
        encodeURIComponent(documentId);

      const response = await fetch(url);
      const result = await response.text();

      if (!response.ok) throw new Error(result);
      setAnswer(result);
    } catch (error) {
      setAnswer("Error: " + error.message);
    } finally {
      setLoading(false);
    }
  }

  async function deleteDocument(id) {
    if (!window.confirm("Delete this document?")) return;

    try {
      const response = await fetch(
        `http://localhost:8080/documents/${id}`,
        { method: "DELETE" }
      );

      const result = await response.text();
      if (!response.ok) throw new Error(result);

      if (String(documentId) === String(id)) {
        setDocumentId("");
        setAnswer("");
      }

      setMessage(result);
      await fetchDocuments();
    } catch (error) {
      setMessage("Delete failed: " + error.message);
    }
  }

  return (
    <div className="app">
      <aside className="sidebar">
        <h2>✦ DocMind</h2>
        <p className="side-label">WORKSPACE</p>
        <div className="side-link">▣ Documents</div>
        <div className="side-link">✦ AI Assistant</div>
        <div className="side-footer">AI-Powered Workspace</div>
      </aside>

      <div className="main">
        <header>
          <div>
            <h1>Document Workspace</h1>
            <p>Upload documents and discover information with AI.</p>
          </div>
          <span className="status">● AI Assistant Ready</span>
        </header>

        <main className="content">
          <section className="welcome">
            <h2>Your documents. Your answers.</h2>
            <p>Upload any text-based PDF and chat with its content.</p>
          </section>

          <div className="stats">
            <div className="stat">
              <span>Total Documents</span>
              <strong>{documents.length}</strong>
            </div>
            <div className="stat">
              <span>Selected Document</span>
              <strong>{documentId || "None"}</strong>
            </div>
            <div className="stat">
              <span>Assistant</span>
              <strong className="green">Ready</strong>
            </div>
          </div>

          <div className="panels">
            <section className="card">
              <h2>Upload PDF</h2>
              <p className="muted">Add a document to your knowledge base.</p>

              <label className="drop-zone">
                <span className="upload-icon">↑</span>
                <strong>Choose your PDF</strong>
                <small>Click to browse files</small>
                <input
                  type="file"
                  accept=".pdf,application/pdf"
                  onChange={(event) =>
                    setFile(event.target.files[0] || null)
                  }
                />
              </label>

              {file && <p className="file-name">📄 {file.name}</p>}

              <button
                className="primary full"
                onClick={uploadDocument}
                disabled={loading}
              >
                {loading ? "Please wait..." : "Upload Document"}
              </button>

              {message && <p className="message">{message}</p>}
            </section>

            <section className="card">
              <h2>Uploaded Documents</h2>
              <p className="muted">Select a document to start chatting.</p>

              <div className="documents">
                {documents.length === 0 ? (
                  <p className="empty">No documents uploaded yet.</p>
                ) : (
                  documents.map((doc) => (
                    <div
                      className={
                        "document " +
                        (String(documentId) === String(doc.id)
                          ? "chosen"
                          : "")
                      }
                      key={doc.id}
                    >
                      <div className="pdf">PDF</div>
                      <div className="doc-info">
                        <strong>{doc.file_name}</strong>
                        <small>ID: {doc.id}</small>
                      </div>
                      <button
                        className="select"
                        onClick={() => {
                          setDocumentId(String(doc.id));
                          setAnswer("");
                        }}
                      >
                        {String(documentId) === String(doc.id)
                          ? "Selected"
                          : "Select"}
                      </button>
                      <button
                        className="delete"
                        onClick={() => deleteDocument(doc.id)}
                      >
                        ×
                      </button>
                    </div>
                  ))
                )}
              </div>
            </section>
          </div>

          <section className="card chat">
            <h2>✦ Chat with your document</h2>
            <p className="muted">
              Ask questions and get answers from your selected PDF.
            </p>

            <div className="selection">
              Selected Document ID: <strong>{documentId || "None"}</strong>
            </div>

            <div className="ask-row">
              <input
                value={question}
                onChange={(event) => setQuestion(event.target.value)}
                onKeyDown={(event) => {
                  if (event.key === "Enter" && !loading) askQuestion();
                }}
                placeholder="Ask a question about your PDF..."
              />
              <button
                className="primary"
                onClick={askQuestion}
                disabled={loading}
              >
                Ask DocMind →
              </button>
            </div>

            {answer && (
              <div className="answer">
                <strong>✦ DocMind Answer</strong>
                <p>{answer}</p>
              </div>
            )}
          </section>

          <footer>© 2026 DocMind | AI-Powered Document Assistant</footer>
        </main>
      </div>
    </div>
  );
}

export default App;