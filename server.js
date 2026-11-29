const express = require("express");
const path = require("path");

const app = express();
const port = process.env.PORT || 3000;

app.get("/health", (req, res) => {
  res.send("ok");
});

app.use(express.static(path.join(__dirname, "public")));

app.listen(port, () => {
  console.log(`AI Council server listening on port ${port}`);
});
