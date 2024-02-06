# Use the official Node.js 14 image as a parent image
FROM node:alpine3.19

# install a text editor for runtime changes
RUN apk add --no-cache nano vim

# Set the working directory inside the container
WORKDIR /price-radar

# Copy the package.json and package-lock.json
# RUN npm init -y

# create react app
RUN npx create-react-app .

# Bundle your app's source code inside the Docker image
COPY ./frontend/react-app/package.json /price-radar/
COPY ./frontend/react-app/src/* /price-radar/src/
COPY ./frontend/react-app/public/* /price-radar/public/

# Install dependencies
RUN cd /price-radar
RUN npm install axios react-router-dom react-chartjs-2 chart.js
RUN export NODE_OPTIONS=--openssl-legacy-provider

# Make port 3000 available outside of this container
EXPOSE 3000

# Run the application
CMD ["npm", "run", "start"]
