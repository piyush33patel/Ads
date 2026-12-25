import { Table, Typography } from 'antd';
import { ForkOutlined } from '@ant-design/icons';
import { ELECTRIC_AZURE } from '../../../theme';
import { SectionCard } from '../../shared/components';

const { Paragraph, Title } = Typography;

const dataSource = [
  {
    key: '1',
    stage: 'Entry',
    responsibility: 'Accept HTTP requests, validate input shape and map routes to application actions.',
  },
  {
    key: '2',
    stage: 'Authorization context',
    responsibility: 'Populate authentication and request attributes such as user email and admin status.',
  },
  {
    key: '3',
    stage: 'Business logic',
    responsibility: 'Resolve data access, apply business rules, compose reports and run domain-specific workflows.',
  },
  {
    key: '4',
    stage: 'Integrations and storage',
    responsibility: 'Talk to AWS services like Athena, Cognito, GAM, Redis, CloudFront, etc.',
  },
  {
    key: '5',
    stage: 'Response',
    responsibility: 'Return structured payloads such as analytics responses, profile data, wrapper metadata, or errors.',
  },
];

const RequestFlowSection = () => (
  <SectionCard
    icon={<ForkOutlined style={{ color: ELECTRIC_AZURE }} />}
    title="Request Flow"
    id="request-flow"
  >
    <Paragraph>
      Most dashboard requests follow the same lifecycle: the frontend calls a controller, the backend resolves auth and
      account context, feature services gather data from one or more sources, and the controller returns a DTO-shaped
      response.
    </Paragraph>

    <Table
      size="small"
      bordered
      pagination={false}
      columns={[
        { title: 'Stage', dataIndex: 'stage', key: 'stage', width: 180 },
        { title: 'Responsibility', dataIndex: 'responsibility', key: 'responsibility' },
      ]}
      dataSource={dataSource}
    />

  </SectionCard>
);

export default RequestFlowSection;
