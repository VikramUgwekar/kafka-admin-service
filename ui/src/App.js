import React, { useEffect, useState } from "react";
import api from "./api";

function App() {
  const [topics, setTopics] = useState([]);
  const [topicDetails, setTopicDetails] = useState(null);
  const [consumerGroups, setConsumerGroups] = useState([]);
  const [consumerGroupDetails, setConsumerGroupDetails] = useState(null);
  const [clusterInfo, setClusterInfo] = useState(null);

  const [topicName, setTopicName] = useState("");
  const [partitions, setPartitions] = useState(1);
  const [replication, setReplication] = useState(1);
  const [consumerGroupName, setConsumerGroupName] = useState("");

  useEffect(() => {
    fetchTopics();
    fetchConsumerGroups();
    fetchClusterInfo();
  }, []);

  const fetchTopics = () => api.get("/topics").then(res => setTopics(res.data));
  const fetchConsumerGroups = () => api.get("/consumers").then(res => setConsumerGroups(res.data));
  const fetchClusterInfo = () => api.get("/cluster").then(res => setClusterInfo(res.data));

  const createTopic = () =>
    api.post(`/topics?name=${topicName}&partitions=${partitions}&replication=${replication}`)
      .then(() => fetchTopics());

  const deleteTopic = (name) =>
    api.delete(`/topics/${name}`).then(() => fetchTopics());

  const describeTopic = (name) =>
    api.get(`/topics/${name}`).then(res => setTopicDetails(res.data));

  const createConsumerGroup = () =>
    api.post(`/consumers?name=${consumerGroupName}`).then(() => fetchConsumerGroups());

  const describeConsumerGroup = (id) =>
    api.get(`/consumers/${id}`).then(res => setConsumerGroupDetails(res.data));

  return (
    <div style={{ padding: "20px" }}>
      <h1>Kafka Admin Dashboard</h1>

      {/* --- Cluster Info --- */}
      <h2>Cluster Info</h2>
      {clusterInfo && (
        <pre>{JSON.stringify(clusterInfo, null, 2)}</pre>
      )}

      {/* --- Topic Management --- */}
      <h2>Topics</h2>
      <input value={topicName} onChange={e => setTopicName(e.target.value)} placeholder="Topic name" />
      <input type="number" value={partitions} onChange={e => setPartitions(e.target.value)} />
      <input type="number" value={replication} onChange={e => setReplication(e.target.value)} />
      <button onClick={createTopic}>Create Topic</button>

      <ul>
        {topics.map((t, idx) => (
          <li key={idx}>
            {t}
            <button onClick={() => describeTopic(t)}>Describe</button>
            <button onClick={() => deleteTopic(t)}>Delete</button>
          </li>
        ))}
      </ul>
      {topicDetails && (
        <pre>{JSON.stringify(topicDetails, null, 2)}</pre>
      )}

      {/* --- Consumer Groups --- */}
      <h2>Consumer Groups</h2>
      <input value={consumerGroupName} onChange={e => setConsumerGroupName(e.target.value)} placeholder="Consumer group name" />
      <button onClick={createConsumerGroup}>Create Consumer Group</button>

      <ul>
        {consumerGroups.map((cg, idx) => (
          <li key={idx}>
            {cg}
            <button onClick={() => describeConsumerGroup(cg)}>Describe</button>
          </li>
        ))}
      </ul>
      {consumerGroupDetails && (
        <pre>{JSON.stringify(consumerGroupDetails, null, 2)}</pre>
      )}
    </div>
  );
}

export default App;
