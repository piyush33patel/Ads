import { Card, Typography } from "antd";
import CustomSkeleton from "../components/CustomSkeleton";
const { Title } = Typography;

const PerformanceOverviewSkeleton = () => {
  return (
    <Card
      style={{ marginBottom: 24, height: 200, display: "flex", flexDirection: "column", justifyContent: "center" }}>
      <Title level={3} style={{ marginBottom: 16 }}>
        Performance Overview
      </Title>
      <div align="center" style={{ paddingTop: 10 }}>
      <CustomSkeleton rows={2} />
      </div>
    </Card>
  )
}
export default PerformanceOverviewSkeleton;