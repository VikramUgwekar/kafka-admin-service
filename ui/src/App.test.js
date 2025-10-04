import { render, screen, fireEvent } from "@testing-library/react";
import App from "./App";
import api from "./api";

// Mock API
jest.mock("./api");

test("renders Kafka Admin Dashboard", () => {
  render(<App />);
  expect(screen.getByText(/Kafka Admin Dashboard/i)).toBeInTheDocument();
});

test("loads and displays topics", async () => {
  api.get.mockResolvedValueOnce({ data: ["test-topic"] });

  render(<App />);
  const topic = await screen.findByText("test-topic");
  expect(topic).toBeInTheDocument();
});

test("create topic button works", async () => {
  api.post.mockResolvedValueOnce({});
  render(<App />);

  fireEvent.change(screen.getByPlaceholderText("Topic name"), {
    target: { value: "new-topic" },
  });
  fireEvent.click(screen.getByText(/Create Topic/i));

  expect(api.post).toHaveBeenCalledWith(
    "/topics?name=new-topic&partitions=1&replication=1"
  );
});
