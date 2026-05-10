import bcrypt
salt = bcrypt.gensalt(rounds=10, prefix=b"2a")
hash = bcrypt.hashpw(b"password", salt)
print(hash.decode('utf-8'))
