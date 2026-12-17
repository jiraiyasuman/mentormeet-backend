import base64
import importlib.util
from pathlib import Path
import uuid, unittest
modpath=Path(__file__).resolve().parents[1]/"migration-tools/import_mongo_messages.py"
spec=importlib.util.spec_from_file_location("migration",modpath)
migration=importlib.util.module_from_spec(spec);spec.loader.exec_module(migration)
def example():
    uid=uuid.uuid4()
    return {"_id":{"$oid":"0123456789abcdef01234567"},"sessionId":{"$binary":{"base64":base64.b64encode(uid.bytes).decode(),"subType":"04"}},
           "senderId":str(uid),"clientMsgId":{"$uuid":str(uuid.uuid4())},
           "senderRole":"MENTOR","sequence":{"$numberLong":"3"},"type":"TEXT","content":"Test message",
           "createdAt":{"$date":{"$numberLong":"1797500000000"}}}
class ImportTest(unittest.TestCase):
    def test_standard_uuid_and_seq(self):
        row=migration.parse(example())
        self.assertEqual(row[1],row[2]);self.assertEqual(row[5],3);self.assertEqual(row[8],"Test message")
    def test_code_validation(self):
        doc=example();doc["type"]="CODE"
        with self.assertRaises(ValueError):migration.parse(doc)
        doc["language"]="JAVA";self.assertEqual(migration.parse(doc)[7],"JAVA")
    def test_legacy_binary_and_oversize(self):
        doc=example();doc["sessionId"]["$binary"]["subType"]="03"
        with self.assertRaises(ValueError):migration.parse(doc)
        doc=example();doc["content"]="😀"*5001
        with self.assertRaises(ValueError):migration.parse(doc)
    def test_blank_and_wrong_role(self):
        for extra in [{"content":"  "},{"senderRole":"ADMIN"},{"sequence":0}]:
            doc=example();doc.update(extra)
            with self.assertRaises(ValueError):migration.parse(doc)
if __name__=="__main__":unittest.main()
